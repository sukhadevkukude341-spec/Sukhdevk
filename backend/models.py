from django.db import models
from django.contrib.auth.models import AbstractBaseUser, BaseUserManager
from django.utils import timezone

# ==========================================
# 1. CUSTOM USER MANAGER
# ==========================================
class AmdiUserManager(BaseUserManager):
    def create_user(self, phone_number, full_name, password=None, role="Villager"):
        if not phone_number:
            raise ValueError("Users must register with a valid mobile/phone number.")
        
        user = self.model(
            phone_number=phone_number.strip().replace(" ", ""),
            full_name=full_name.strip(),
            role=role,
        )
        
        # Superadmin configuration bypasses regular Admin approvals
        if phone_number == "9834311507":
            user.role = "Superadmin"
            user.is_approved = True
        elif role == "Admin":
            user.is_approved = False  # Strict Admin Activation Guard
        else:
            user.is_approved = True   # Villagers bypass admin activation

        user.set_password(password)
        user.save(using=self._db)
        return user

    def create_superuser(self, phone_number, full_name, password=None):
        user = self.create_user(
            phone_number=phone_number,
            full_name=full_name,
            password=password,
            role="Superadmin"
        )
        user.is_staff = True
        user.is_superuser = True
        user.is_approved = True
        user.save(using=self._db)
        return user

# ==========================================
# 2. CUSTOM USER SYSTEM (AUTHENTICATION SYSTEM)
# ==========================================
class User(AbstractBaseUser):
    ROLE_CHOICES = (
        ("Superadmin", "Superadmin"),
        ("Admin", "Admin"),
        ("Villager", "Villager"),
    )

    phone_number = models.CharField(max_length=15, unique=True, db_index=True)
    full_name = models.CharField(max_length=255)
    role = models.CharField(max_length=20, choices=ROLE_CHOICES, default="Villager")
    
    # Active controls for Admin registration approvals
    is_approved = models.BooleanField(default=True, db_index=True)
    
    # Django specific flags
    is_active = models.BooleanField(default=True)
    is_staff = models.BooleanField(default=False)
    is_superuser = models.BooleanField(default=False)
    
    date_joined = models.DateTimeField(default=timezone.now)
    fcm_token = models.CharField(max_length=512, blank=True, null=True)

    objects = AmdiUserManager()

    USERNAME_FIELD = "phone_number"
    REQUIRED_FIELDS = ["full_name"]

    def __str__(self):
        return f"{self.full_name} ({self.phone_number}) - {self.role}"

    @property
    def has_admin_privileges(self):
        return self.role in ["Superadmin", "Admin"]

# ==========================================
# 3. SHEET RECORD MODEL (EXCEL SHEET DATA)
# ==========================================
class SheetRecord(models.Model):
    """
    Excel/Google Sheets Import parsed results.
    Strict Row-level Security is enforced by citizen_phone ("ज्याची त्यालाच प्रोफाईल").
    """
    citizen_phone = models.CharField(max_length=15, db_index=True, help_text="Used to uniquely sync with the citizen's profile.")
    full_name = models.CharField(max_length=255, help_text="Citizen name parsed from sheet.")
    title = models.CharField(max_length=255, help_text="E.g., घरपट्टी कर २०२६, पाणीपट्टी बिल २०२६")
    amount = models.DecimalField(max_digits=12, decimal_places=2, default=0.0)
    due_date = models.CharField(max_length=100, blank=True, null=True)
    status = models.CharField(max_length=50, default="Unpaid", help_text="Paid or Unpaid status")
    
    # Stores dynamic column variables from arbitrary excel formats as key-value pairs
    extra_details = models.TextField(blank=True, help_text="JSON or text block containing all leftover columns.")
    
    created_at = models.DateTimeField(auto_now_add=True)
    updated_at = models.DateTimeField(auto_now=True)

    class Meta:
        ordering = ["-id"]

    def __str__(self):
        return f"{self.title} - {self.full_name} ({self.amount} Rs)"

# ==========================================
# 4. STANDARD GRAMPANCHAYAT BILLS (INTERNAL ENGINE)
# ==========================================
class GrampanchayatBill(models.Model):
    BILL_TYPES = (
        ("House Tax", "House Tax (घरपट्टी)"),
        ("Water Bill", "Water Bill (पाणीपट्टी)"),
        ("Other", "Other Taxes"),
    )
    
    bill_type = models.CharField(max_length=50, choices=BILL_TYPES)
    consumer_id = models.CharField(max_length=100, db_index=True)
    owner_name = models.CharField(max_length=255)
    owner_phone = models.CharField(max_length=15, db_index=True)
    amount = models.DecimalField(max_digits=10, decimal_places=2)
    due_date = models.DateField()
    status = models.CharField(max_length=20, default="Unpaid") # Paid or Unpaid
    
    # Download file path (linked securely to Firebase Storage or Public Media)
    file_cloud_url = models.URLField(max_length=500, blank=True, null=True)
    file_size_str = models.CharField(max_length=20, default="350 KB")

    created_at = models.DateTimeField(auto_now_add=True)

    def __str__(self):
        return f"{self.bill_type} - {self.owner_name} ({self.amount} Rs)"

# ==========================================
# 5. DUAL STORAGE CHAT PLATFORM
# ==========================================
class ChatGroup(models.Model):
    name = models.CharField(max_length=100)
    description = models.TextField(blank=True)
    created_at = models.DateTimeField(auto_now_add=True)

    def __str__(self):
        return self.name

class ChatMessage(models.Model):
    group = models.ForeignKey(ChatGroup, on_delete=models.CASCADE, related_name="messages")
    sender = models.ForeignKey(User, on_delete=models.CASCADE, related_name="sent_messages")
    message_text = models.TextField(blank=True)
    
    # Storage mapping fields for multi-media sharing
    attachment_name = models.CharField(max_length=255, blank=True, null=True)
    attachment_type = models.CharField(max_length=50, blank=True, null=True) # Photo, Video, Document, Audio
    attachment_cloud_url = models.URLField(max_length=1000, blank=True, null=True) # Direct Firebase Storage URL
    attachment_size = models.CharField(max_length=20, blank=True, null=True)

    timestamp = models.DateTimeField(default=timezone.now, db_index=True)

    class Meta:
        ordering = ["timestamp"]

    def __str__(self):
        return f"{self.sender.full_name}: {self.message_text[:30]}"
