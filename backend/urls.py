from django.urls import path
from .views import (
    register_user_api,
    login_user_api,
    approve_admin_api,
    import_sheet_records_api,
    view_sheet_records_api,
    upload_chat_media_api
)

urlpatterns = [
    # 1. Registration, Login, and Activation Guard Gateways
    path("api/auth/register/", register_user_api, name="register_user_api"),
    path("api/auth/login/", login_user_api, name="login_user_api"),

    # 2. Superadmin Approval Administration Consolidation
    path("api/superadmin/approve-admin/", approve_admin_api, name="approve_admin_api"),

    # 3. Dynamic Google Sheet Parsing and Excel Sync Engines
    path("api/data/import/", import_sheet_records_api, name="import_sheet_records_api"),

    # 4. Row-Level Security "ज्याची त्यालाच प्रोफाईल" Privacy Filtering
    path("api/data/view/", view_sheet_records_api, name="view_sheet_records_api"),

    # 5. Firebase Storage Universal Media Upload Stream Handlers
    path("api/media/upload/", upload_chat_media_api, name="upload_chat_media_api"),
]
