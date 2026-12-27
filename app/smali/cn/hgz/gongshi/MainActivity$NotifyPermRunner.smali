.class Lcn/hgz/gongshi/MainActivity$NotifyPermRunner;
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
    name = "NotifyPermRunner"
.end annotation


# instance fields
.field private final act:Lcn/hgz/gongshi/MainActivity;


# direct methods
.method constructor <init>(Lcn/hgz/gongshi/MainActivity;)V
    .locals 0

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lcn/hgz/gongshi/MainActivity$NotifyPermRunner;->act:Lcn/hgz/gongshi/MainActivity;

    return-void
.end method


# virtual methods
.method public run()V
    .locals 5

    iget-object v0, p0, Lcn/hgz/gongshi/MainActivity$NotifyPermRunner;->act:Lcn/hgz/gongshi/MainActivity;

    invoke-static {v0}, Lcn/hgz/gongshi/widget/RemindService;->ensureChannel(Landroid/content/Context;)V

    sget v1, Landroid/os/Build$VERSION;->SDK_INT:I

    const/16 v2, 0x21

    if-lt v1, v2, :cond_2

    :try_start_0
    const-string v2, "android.permission.POST_NOTIFICATIONS"

    invoke-virtual {v0, v2}, Landroid/content/Context;->checkSelfPermission(Ljava/lang/String;)I

    move-result v1

    if-nez v1, :cond_0

    return-void

    :cond_0
    const-string v1, "gongshi_remind"

    const/4 v2, 0x0

    invoke-virtual {v0, v1, v2}, Landroid/content/Context;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;

    move-result-object v1

    const-string v2, "askedNotifyPerm"

    const/4 v3, 0x0

    invoke-interface {v1, v2, v3}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z

    move-result v2

    if-eqz v2, :cond_1

    new-instance v1, Lcn/hgz/gongshi/MainActivity$NotifySettingsRunner;

    invoke-direct {v1, v0}, Lcn/hgz/gongshi/MainActivity$NotifySettingsRunner;-><init>(Lcn/hgz/gongshi/MainActivity;)V

    invoke-virtual {v1}, Lcn/hgz/gongshi/MainActivity$NotifySettingsRunner;->run()V

    return-void

    :cond_1
    invoke-interface {v1}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    move-result-object v1

    const-string v2, "askedNotifyPerm"

    const/4 v3, 0x1

    invoke-interface {v1, v2, v3}, Landroid/content/SharedPreferences$Editor;->putBoolean(Ljava/lang/String;Z)Landroid/content/SharedPreferences$Editor;

    move-result-object v1

    invoke-interface {v1}, Landroid/content/SharedPreferences$Editor;->apply()V

    const/16 v1, 0x7d1

    const/4 v3, 0x1

    new-array v3, v3, [Ljava/lang/String;

    const/4 v4, 0x0

    const-string v2, "android.permission.POST_NOTIFICATIONS"

    aput-object v2, v3, v4

    invoke-virtual {v0, v3, v1}, Lcn/hgz/gongshi/MainActivity;->requestPermissions([Ljava/lang/String;I)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    return-void

    :catch_0
    move-exception v1

    new-instance v1, Lcn/hgz/gongshi/MainActivity$NotifySettingsRunner;

    invoke-direct {v1, v0}, Lcn/hgz/gongshi/MainActivity$NotifySettingsRunner;-><init>(Lcn/hgz/gongshi/MainActivity;)V

    invoke-virtual {v1}, Lcn/hgz/gongshi/MainActivity$NotifySettingsRunner;->run()V

    return-void

    :cond_2
    sget v1, Landroid/os/Build$VERSION;->SDK_INT:I

    const/16 v2, 0x18

    if-ge v1, v2, :cond_3

    return-void

    :cond_3
    :try_start_1
    const-string v1, "notification"

    invoke-virtual {v0, v1}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Landroid/app/NotificationManager;

    if-nez v1, :cond_4

    return-void

    :cond_4
    invoke-virtual {v1}, Landroid/app/NotificationManager;->areNotificationsEnabled()Z

    move-result v1

    if-nez v1, :cond_5

    new-instance v1, Lcn/hgz/gongshi/MainActivity$NotifySettingsRunner;

    invoke-direct {v1, v0}, Lcn/hgz/gongshi/MainActivity$NotifySettingsRunner;-><init>(Lcn/hgz/gongshi/MainActivity;)V

    invoke-virtual {v1}, Lcn/hgz/gongshi/MainActivity$NotifySettingsRunner;->run()V
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_1

    :cond_5
    return-void

    :catch_1
    move-exception v1

    return-void
.end method
