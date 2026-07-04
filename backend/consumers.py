import json
from channels.generic.websocket import AsyncWebsocketConsumer
from channels.db import database_sync_to_async
from django.utils import timezone

# Import models
from .models import User, ChatGroup, ChatMessage

class AmdiVillageChatConsumer(AsyncWebsocketConsumer):
    async def connect(self):
        """
        Invoked when a user initializes a real-time connection to the Chatting Room.
        """
        self.group_name = "amdi_village_general"

        # Join the broadcast group
        await self.channel_layer.group_add(
            self.group_name,
            self.channel_name
        )
        await self.accept()

    async def disconnect(self, close_code):
        """
        Invoked when the user disconnects or turns off their mobile phone client.
        """
        await self.channel_layer.group_discard(
            self.group_name,
            self.channel_name
        )

    async def receive(self, text_data):
        """
        Invoked when a client dispatches a new real-time payload (chat message, image sharing, or delete command).
        """
        data = json.loads(text_data)
        action = data.get("action", "message") # message OR delete

        if action == "delete":
            # 1. Moderator cascade: Admin & Superadmin can purge any message instantly
            message_id = data.get("messageId")
            caller_phone = data.get("callerPhone")
            
            is_authorized = await self.verify_moderator_rights(caller_phone)
            if is_authorized and message_id:
                success = await self.delete_message_record(message_id)
                if success:
                    # Broadcast purge update down to all connected devices
                    await self.channel_layer.group_send(
                        self.group_name,
                        {
                            "type": "chat_message_deleted",
                            "messageId": message_id
                        }
                    )
            return

        # 2. Standard Chat dispatch pipeline
        sender_phone = data.get("senderPhone", "")
        message_text = data.get("messageText", "").strip()
        
        # Attachment attributes (from direct Firebase Storage streams)
        attachment_name = data.get("attachmentName", None)
        attachment_type = data.get("attachmentType", None)
        attachment_url = data.get("attachmentCloudUrl", None)
        attachment_size = data.get("attachmentSize", None)

        if not sender_phone or (not message_text and not attachment_url):
            return

        # Write to SQLite/Postgres cloud instance asynchronously
        msg_obj = await self.persist_chat_message(
            phone=sender_phone,
            text=message_text,
            name=attachment_name,
            att_type=attachment_type,
            url=attachment_url,
            size=attachment_size
        )

        if msg_obj:
            # Broadcast state packet back to all online room instances
            await self.channel_layer.group_send(
                self.group_name,
                {
                    "type": "chat_message_payload",
                    "payload": {
                        "id": msg_obj["id"],
                        "senderPhone": sender_phone,
                        "senderName": msg_obj["sender_name"],
                        "senderRole": msg_obj["sender_role"],
                        "messageText": message_text,
                        "attachmentName": attachment_name,
                        "attachmentType": attachment_type,
                        "attachmentCloudUrl": attachment_url,
                        "attachmentSize": attachment_size,
                        "timestamp": msg_obj["timestamp"]
                    }
                }
            )

    # Broadcast event handlers
    async def chat_message_payload(self, event):
        await self.send(text_data=json.dumps({
            "action": "new_message",
            "data": event["payload"]
        }))

    async def chat_message_deleted(self, event):
        await self.send(text_data=json.dumps({
            "action": "delete_message",
            "messageId": event["messageId"]
        }))

    # Async Database Adapters
    @database_sync_to_async
    def verify_moderator_rights(self, phone):
        user = User.objects.filter(phone_number=phone).first()
        if user and (user.role == "Superadmin" or (user.role == "Admin" and user.is_approved)):
            return True
        return False

    @database_sync_to_async
    def delete_message_record(self, msg_id):
        try:
            ChatMessage.objects.filter(id=msg_id).delete()
            return True
        except Exception:
            return False

    @database_sync_to_async
    def persist_chat_message(self, phone, text, name, att_type, url, size):
        try:
            user = User.objects.filter(phone_number=phone).first()
            if not user:
                return None
            
            # Use general default group or initialize one
            group, _ = ChatGroup.objects.get_or_create(name="General Chat")
            
            msg = ChatMessage.objects.create(
                group=group,
                sender=user,
                message_text=text,
                attachment_name=name,
                attachment_type=att_type,
                attachment_cloud_url=url,
                attachment_size=size,
                timestamp=timezone.now()
            )

            return {
                "id": msg.id,
                "sender_name": user.full_name,
                "sender_role": user.role,
                "timestamp": msg.timestamp.strftime("%Y-%m-%d %H:%M:%S")
            }
        except Exception as e:
            return None
