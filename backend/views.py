import io
import json
import logging
import pandas as pd
import requests
from django.shortcuts import get_object_or_404
from django.http import JsonResponse, HttpResponse
from django.views.decorators.csrf import csrf_exempt
from django.utils import timezone
from django.contrib.auth import authenticate

# Import models & configs
from .models import User, SheetRecord, GrampanchayatBill, ChatGroup, ChatMessage
from .firebase_config import get_storage_bucket, send_push_notification, broadcast_notification_to_topic

logger = logging.getLogger("amdigaon.views")

# Simple JWT-like mock token generator for authentication
def generate_user_token(user):
    return f"jwt-token-{user.role.lower()}-{user.phone_number}-{int(timezone.now().timestamp())}"

def get_authenticated_user(request):
    """
    Helper function to validate custom authorization header: Token <token>
    """
    auth_header = request.headers.get("Authorization", "")
    if not auth_header.startswith("Token "):
        return None
    token = auth_header.split(" ")[1]
    
    # Simple lookup of registered user token in real production would use pyjwt
    try:
        parts = token.split("-")
        if len(parts) >= 4:
            phone_number = parts[2]
            return User.objects.filter(phone_number=phone_number).first()
    except Exception:
        pass
    return None

# ==================================================
# 1. CORE AUTH GATES: SIGNUP, LOGIN & ACTIVATION GUARD
# ==================================================
@csrf_exempt
def register_user_api(request):
    if request.method != "POST":
        return JsonResponse({"error": "Method not allowed"}, status=405)
    
    try:
        data = json.loads(request.body)
        phone = data.get("phoneNumber", "").strip().replace(" ", "")
        full_name = data.get("fullName", "").strip()
        password = data.get("password", "")
        role = data.get("role", "Villager")

        if not phone or not full_name or not password:
            return JsonResponse({"error": "Please provide mobile number, full name and password"}, status=400)

        if User.objects.filter(phone_number=phone).exists():
            return JsonResponse({"error": "This phone number is already registered!"}, status=400)

        # Create user via custom manager
        user = User.objects.create_user(
            phone_number=phone,
            full_name=full_name,
            password=password,
            role=role
        )

        response_data = {
            "phoneNumber": user.phone_number,
            "fullName": user.full_name,
            "role": user.role,
            "isApproved": user.is_approved,
        }

        if user.role == "Admin" and not user.is_approved:
            response_data["message"] = "Admin signup success. Pending approval from Superadmin."
        else:
            response_data["message"] = "Signup completed successfully!"

        return JsonResponse(response_data, status=201)

    except Exception as e:
        logger.error(f"Signup exception: {str(e)}")
        return JsonResponse({"error": "Something went wrong on the server"}, status=500)

@csrf_exempt
def login_user_api(request):
    if request.method != "POST":
        return JsonResponse({"error": "Method not allowed"}, status=405)

    try:
        data = json.loads(request.body)
        phone = data.get("phoneNumber", "").strip().replace(" ", "")
        password = data.get("password", "")

        user = User.objects.filter(phone_number=phone).first()
        if not user or not user.check_password(password):
            return JsonResponse({"error": "अवैध मोबाईल क्रमांक किंवा पासवर्ड!"}, status=401)

        # Strict Admin Activation Guard check
        if user.role == "Admin" and not user.is_approved:
            return JsonResponse({
                "error": "तुमचे ॲडमिन अकाउंट अद्याप सुपर ॲडमिन कडून मंजूर केलेले नाही. कृपया वाट पहा. (Admin status pending)"
            }, status=403)

        # Successful login path
        token = generate_user_token(user)
        return JsonResponse({
            "token": token,
            "user": {
                "phoneNumber": user.phone_number,
                "fullName": user.full_name,
                "role": user.role,
                "isApproved": user.is_approved
            }
        })

    except Exception as e:
        logger.error(f"Login exception: {str(e)}")
        return JsonResponse({"error": "Internal authentication error"}, status=500)

# ==================================================
# 2. SUPERADMIN APPROVAL CONSOLE CONTROLLER
# ==================================================
@csrf_exempt
def approve_admin_api(request):
    """
    Endpoint: /api/superadmin/approve-admin/
    Only the pre-defined Superadmin (9834311507) can call this API to approve pending admins.
    """
    if request.method != "POST":
        return JsonResponse({"error": "Method not allowed"}, status=405)

    caller = get_authenticated_user(request)
    if not caller or caller.role != "Superadmin" or caller.phone_number != "9834311507":
        return JsonResponse({"error": "Unauthorized override. Only Superadmin is permitted."}, status=403)

    try:
        data = json.loads(request.body)
        target_phone = data.get("targetPhoneNumber", "").strip()
        approve = data.get("approve", True)

        target_user = User.objects.filter(phone_number=target_phone, role="Admin").first()
        if not target_user:
            return JsonResponse({"error": "Admin account not found with the specified phone number"}, status=404)

        target_user.is_approved = approve
        target_user.save()

        # Send push notification to target admin regarding activation
        if target_user.fcm_token:
            status_word = "मंजूर (Approved)" if approve else "अस्वीकृत (Disabled)"
            send_push_notification(
                token=target_user.fcm_token,
                title="तुमचे खाते सक्रिय झाले! 🎉",
                body=f"तुमचे आमडी आमचे गाव ॲडमिन खाते {status_word} केले गेले आहे."
            )

        return JsonResponse({
            "message": f"Admin status for {target_user.full_name} successfully toggled to {approve}"
        })

    except Exception as e:
        return JsonResponse({"error": str(e)}, status=500)

# ==================================================
# 3. GOOGLE SHEET & CSV EXCEL PARSING ENGINE
# ==================================================
def parse_google_sheet_url_to_csv(url):
    """Converts standard view URL to export format."""
    if "/edit" in url:
        return url.split("/edit")[0] + "/export?format=csv"
    return url

@csrf_exempt
def import_sheet_records_api(request):
    """
    Superadmin and Approved Admins paste a Google Sheet link or raw CSV text.
    Uses pandas to extract columns dynamically and inserts into SQLite/Postgres.
    """
    if request.method != "POST":
        return JsonResponse({"error": "Method not allowed"}, status=405)

    caller = get_authenticated_user(request)
    if not caller or not caller.has_admin_privileges or (caller.role == "Admin" and not caller.is_approved):
        return JsonResponse({"error": "Unauthorized. Requires approved Admin access."}, status=403)

    try:
        data = json.loads(request.body)
        is_url_mode = data.get("isUrl", True)
        input_data = data.get("input", "").strip()

        if not input_data:
            return JsonResponse({"error": "Empty input payload received"}, status=400)

        csv_content = ""
        if is_url_mode:
            csv_url = parse_google_sheet_url_to_csv(input_data)
            response = requests.get(csv_url, timeout=15)
            if response.status_status != 200:
                return JsonResponse({"error": "Failed to fetch CSV data from the Google Sheet link. Ensure it is shared publicly."}, status=400)
            csv_content = response.text
        else:
            csv_content = input_data

        # Use pandas to read the CSV content cleanly
        df = pd.read_csv(io.StringIO(csv_content))
        
        # Clean columns to facilitate matching
        df.columns = [str(c).strip().lower() for c in df.columns]
        
        # Smart mapping keywords
        phone_cols = ["phone", "mobile", "संपर्क", "मोबाईल", "नंबर", "user_id", "क्रमांक"]
        name_cols = ["name", "citizen", "नाव", "धारक", "ग्रामस्थ", "पूर्ण नाव"]
        title_cols = ["title", "tax", "bill", "कर", "पट्टी", "तपशील"]
        amount_cols = ["amount", "rupees", "rs", "रक्कम", "रुपये", "बाकी"]
        date_cols = ["due", "date", "दिनांक", "तारीख", "मुदत"]
        status_cols = ["status", "paid", "unpaid", "स्थिती", "भरणा", "अवस्था"]

        def find_mapped_column(available_cols, keywords):
            for col in available_cols:
                if any(kw in col for kw in keywords):
                    return col
            return None

        col_phone = find_mapped_column(df.columns, phone_cols) or df.columns[0]
        col_name = find_mapped_column(df.columns, name_cols) or (df.columns[1] if len(df.columns) > 1 else df.columns[0])
        col_title = find_mapped_column(df.columns, title_cols) or (df.columns[2] if len(df.columns) > 2 else df.columns[0])
        col_amount = find_mapped_column(df.columns, amount_cols) or (df.columns[3] if len(df.columns) > 3 else df.columns[0])
        col_date = find_mapped_column(df.columns, date_cols) or (df.columns[4] if len(df.columns) > 4 else df.columns[0])
        col_status = find_mapped_column(df.columns, status_cols) or (df.columns[5] if len(df.columns) > 5 else df.columns[0])

        records_to_create = []
        for _, row in df.iterrows():
            phone_raw = str(row.get(col_phone, "")).strip().replace(" ", "").replace("-", "")
            # Basic mobile formatting extraction
            if not phone_raw or phone_raw == "nan":
                continue
                
            name_raw = str(row.get(col_name, "Resident")).strip()
            title_raw = str(row.get(col_title, "Village Tax/Bill")).strip()
            amount_val = 0.0
            try:
                amount_val = float(str(row.get(col_amount, "0")).replace(",", "").strip())
            except Exception:
                pass
            
            date_raw = str(row.get(col_date, "N/A")).strip()
            status_raw = str(row.get(col_status, "Unpaid")).strip()

            # Gather unused columns as additional details
            extra_cols = []
            for col in df.columns:
                if col not in [col_phone, col_name, col_title, col_amount, col_date, col_status]:
                    val = str(row.get(col, "")).strip()
                    if val and val != "nan":
                        extra_cols.append(f"{col.title()}: {val}")
            
            extra_details_str = "\n".join(extra_cols)

            records_to_create.append(
                SheetRecord(
                    citizen_phone=phone_raw,
                    full_name=name_raw,
                    title=title_raw,
                    amount=amount_val,
                    due_date=date_raw,
                    status=status_raw,
                    extra_details=extra_details_str
                )
            )

        if records_to_create:
            # Clear old records first or append
            SheetRecord.objects.all().delete()
            SheetRecord.objects.bulk_create(records_to_create)
            
            # FCM Notification broadcast informing the village of sheet database updates
            broadcast_notification_to_topic(
                topic="all_villagers",
                title="नवीन कर व बिल अहवाल जाहीर! 📊",
                body="तुमचे चालू महिन्याचे कर/बिल डिजिटल रेकॉर्डस अपलोड केले आहेत. कृपया तपासा."
            )

            return JsonResponse({"message": f"Successfully parsed and imported {len(records_to_create)} records!"})
        else:
            return JsonResponse({"error": "No valid data rows found in the sheet structure"}, status=400)

    except Exception as e:
        logger.error(f"Sheet import exception: {str(e)}")
        return JsonResponse({"error": f"Parsing failure: {str(e)}"}, status=500)

# ==================================================
# 4. ROW-LEVEL SECURITY PRIVACY VIEW ("ज्याची त्यालाच प्रोफाईल")
# ==================================================
def view_sheet_records_api(request):
    """
    Endpoint: /api/data/view/
    Row-Level Security enforces privacy checks automatically:
    - Villagers ONLY view records belonging strictly to their verified mobile number.
    - Admins/Superadmins view the full compiled dataset on their master panel.
    """
    if request.method != "GET":
        return JsonResponse({"error": "Method not allowed"}, status=405)

    caller = get_authenticated_user(request)
    if not caller:
        return JsonResponse({"error": "Authentication token required"}, status=401)

    try:
        if caller.role in ["Superadmin", "Admin"]:
            # Admins get full compiled master lists
            records = SheetRecord.objects.all()
        else:
            # Strictly filter dynamically by caller registration number
            records = SheetRecord.objects.filter(citizen_phone=caller.phone_number)

        result = []
        for r in records:
            result.append({
                "id": r.id,
                "citizenPhone": r.citizen_phone,
                "fullName": r.full_name,
                "title": r.title,
                "amount": float(r.amount),
                "dueDate": r.due_date,
                "status": r.status,
                "extraDetails": r.extra_details
            })
            
        return JsonResponse({"records": result})

    except Exception as e:
        return JsonResponse({"error": str(e)}, status=500)

# ==================================================
# 5. FIREBASE STORAGE MEDIA UPLOAD/DOWNLOAD PIPELINE
# ==================================================
@csrf_exempt
def upload_chat_media_api(request):
    """
    Takes a multipart file upload, streams it to Firebase Storage directly,
    and returns secure public links for native Android DownloadManager consumption.
    """
    if request.method != "POST":
        return JsonResponse({"error": "Method not allowed"}, status=405)

    caller = get_authenticated_user(request)
    if not caller:
        return JsonResponse({"error": "Unauthorized access"}, status=401)

    try:
        uploaded_file = request.FILES.get("file")
        file_type = request.POST.get("type", "Document") # Photo, Video, Audio, Document
        
        if not uploaded_file:
            return JsonResponse({"error": "No file uploaded"}, status=400)

        # Upload straight to Firebase Storage bucket
        bucket = get_storage_bucket()
        timestamp_str = int(timezone.now().timestamp())
        blob_path = f"chat_media/{timestamp_str}_{uploaded_file.name}"
        blob = bucket.blob(blob_path)

        # Stream write
        blob.upload_from_file(uploaded_file, content_type=uploaded_file.content_type)
        
        # Make the media link public or generate a 1-year secure signed URL
        blob.make_public()
        cloud_url = blob.public_url

        # Format readable file sizes
        bytes_size = uploaded_file.size
        if bytes_size < 1024 * 1024:
            size_str = f"{round(bytes_size / 1024, 1)} KB"
        else:
            size_str = f"{round(bytes_size / (1024 * 1024), 1)} MB"

        return JsonResponse({
            "success": True,
            "attachmentName": uploaded_file.name,
            "attachmentType": file_type,
            "attachmentCloudUrl": cloud_url,
            "attachmentSize": size_str
        })

    except Exception as e:
        logger.error(f"Media upload exception: {str(e)}")
        return JsonResponse({"error": f"Failed to upload media: {str(e)}"}, status=500)
