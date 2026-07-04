import os
import logging
import firebase_admin
from firebase_admin import credentials, messaging, storage

# Setup logging
logger = logging.getLogger("amdigaon.firebase")

# Initialize Firebase App
_firebase_app = None

def initialize_firebase():
    """
    Initializes the server-side Firebase Admin SDK using secure environment credentials.
    Supports either a path to service account credentials or a raw JSON string.
    """
    global _firebase_app
    if _firebase_app is not None:
        return _firebase_app

    try:
        # 1. Fetch credentials from environment
        cred_path = os.getenv("FIREBASE_SERVICE_ACCOUNT_KEY_PATH")
        bucket_name = os.getenv("FIREBASE_STORAGE_BUCKET_NAME")

        if not bucket_name:
            raise ValueError("FIREBASE_STORAGE_BUCKET_NAME environment variable is missing.")

        if cred_path and os.path.exists(cred_path):
            cred = credentials.Certificate(cred_path)
            logger.info(f"Initializing Firebase with certificate file: {cred_path}")
        else:
            # Fallback: Attempt initialization with default application credentials (GCP environment)
            cred = credentials.ApplicationDefault()
            logger.info("Initializing Firebase using Application Default Credentials (ADC).")

        _firebase_app = firebase_admin.initialize_app(cred, {
            'storageBucket': bucket_name
        })
        logger.info("Firebase Admin SDK successfully initialized.")
        return _firebase_app

    except Exception as e:
        logger.error(f"Failed to initialize Firebase Admin SDK: {str(e)}")
        raise e

def get_storage_bucket():
    """
    Returns the initialized Firebase Storage bucket reference for media uploads/downloads.
    """
    initialize_firebase()
    return storage.bucket()

def send_push_notification(token: str, title: str, body: str, data: dict = None):
    """
    Sends a targeted FCM Push Notification to a villager or admin device.
    """
    initialize_firebase()
    try:
        message = messaging.Message(
            notification=messaging.Notification(
                title=title,
                body=body
            ),
            data=data or {},
            token=token
        )
        response = messaging.send(message)
        logger.info(f"FCM Notification sent successfully: {response}")
        return response
    except Exception as e:
        logger.error(f"FCM Notification dispatch failed: {str(e)}")
        return None

def broadcast_notification_to_topic(topic: str, title: str, body: str, data: dict = None):
    """
    Broadcasts a notification to a specific topic (e.g., 'all_villagers', 'bills_update').
    """
    initialize_firebase()
    try:
        message = messaging.Message(
            notification=messaging.Notification(
                title=title,
                body=body
            ),
            data=data or {},
            topic=topic
        )
        response = messaging.send(message)
        logger.info(f"FCM Broadcast sent successfully to topic '{topic}': {response}")
        return response
    except Exception as e:
        logger.error(f"FCM Topic Broadcast failed: {str(e)}")
        return None
