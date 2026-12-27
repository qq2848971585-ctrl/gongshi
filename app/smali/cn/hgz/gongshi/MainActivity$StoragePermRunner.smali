.class Lcn/hgz/gongshi/MainActivity$StoragePermRunner;
.super Ljava/lang/Object;
.source "MainActivity.java"

# interfaces
.implements Ljava/lang/Runnable;


# annotations
.annotation system Ldalvik/annotation/EnclosingClass;
    value = Lcn/hgz/gongshi/MainActivity;
.end annotation

.annotation system Ldalvik/annotation/InnerClass;
    accessFlags = 0x8
    name = "StoragePermRunner"
.end annotation


# instance fields
.field private final act:Lcn/hgz/gongshi/MainActivity;


# direct methods
.method constructor <init>(Lcn/hgz/gongshi/MainActivity;)V
    .locals 0

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lcn/hgz/gongshi/MainActivity$StoragePermRunner;->act:Lcn/hgz/gongshi/MainActivity;

    return-void
.end method


# virtual methods
.method public run()V
    .locals 4

    iget-object v0, p0, Lcn/hgz/gongshi/MainActivity$StoragePermRunner;->act:Lcn/hgz/gongshi/MainActivity;

    :try_start_0
    sget v1, Landroid/os/Build$VERSION;->SDK_INT:I

    const/16 v2, 0x17

    if-lt v1, v2, :cond_0

    const/4 v1, 0x1

    new-array v1, v1, [Ljava/lang/String;

    const/4 v2, 0x0

    const-string v3, "android.permission.WRITE_EXTERNAL_STORAGE"

    aput-object v3, v1, v2

    const/16 v2, 0x7d2

    invoke-virtual {v0, v1, v2}, Lcn/hgz/gongshi/MainActivity;->requestPermissions([Ljava/lang/String;I)V

    :cond_0
    new-instance v1, Lcn/hgz/gongshi/MainActivity$ToastRunner;

    const-string v2, "\u8bf7\u5141\u8bb8\u5b58\u50a8\u6743\u9650\uff0c\u6388\u6743\u540e\u8bf7\u518d\u6b21\u5bfc\u51fa"

    invoke-direct {v1, v0, v2}, Lcn/hgz/gongshi/MainActivity$ToastRunner;-><init>(Lcn/hgz/gongshi/MainActivity;Ljava/lang/String;)V

    invoke-virtual {v0, v1}, Lcn/hgz/gongshi/MainActivity;->runOnUiThread(Ljava/lang/Runnable;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    return-void

    :catch_0
    move-exception v0

    return-void
.end method
