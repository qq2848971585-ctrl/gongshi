.class Lcn/hgz/gongshi/MainActivity$PinRunner;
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
    name = "PinRunner"
.end annotation


# instance fields
.field private final act:Lcn/hgz/gongshi/MainActivity;


# direct methods
.method constructor <init>(Lcn/hgz/gongshi/MainActivity;)V
    .locals 0

    .line 681
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lcn/hgz/gongshi/MainActivity$PinRunner;->act:Lcn/hgz/gongshi/MainActivity;

    return-void
.end method


# virtual methods
.method public run()V
    .locals 5

    .line 683
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    const/16 v1, 0x1a

    const/4 v2, 0x1

    if-ge v0, v1, :cond_0

    .line 684
    iget-object v0, p0, Lcn/hgz/gongshi/MainActivity$PinRunner;->act:Lcn/hgz/gongshi/MainActivity;

    const-string v1, "\u7cfb\u7edf\u7248\u672c\u8fc7\u4f4e\uff0c\u8bf7\u5728\u684c\u9762\u957f\u6309\u6dfb\u52a0\u5c0f\u90e8\u4ef6"

    invoke-static {v0, v1, v2}, Landroid/widget/Toast;->makeText(Landroid/content/Context;Ljava/lang/CharSequence;I)Landroid/widget/Toast;

    move-result-object v0

    invoke-virtual {v0}, Landroid/widget/Toast;->show()V

    .line 685
    return-void

    .line 688
    :cond_0
    :try_start_0
    iget-object v0, p0, Lcn/hgz/gongshi/MainActivity$PinRunner;->act:Lcn/hgz/gongshi/MainActivity;

    .line 689
    invoke-static {v0}, Landroid/appwidget/AppWidgetManager;->getInstance(Landroid/content/Context;)Landroid/appwidget/AppWidgetManager;

    move-result-object v0

    .line 690
    invoke-virtual {v0}, Landroid/appwidget/AppWidgetManager;->isRequestPinAppWidgetSupported()Z

    move-result v1

    if-nez v1, :cond_1

    .line 691
    iget-object v0, p0, Lcn/hgz/gongshi/MainActivity$PinRunner;->act:Lcn/hgz/gongshi/MainActivity;

    const-string v1, "\u957f\u6309\u684c\u9762 \u2192 \u5c0f\u90e8\u4ef6 \u2192 \u5de5\u65f6"

    invoke-static {v0, v1, v2}, Landroid/widget/Toast;->makeText(Landroid/content/Context;Ljava/lang/CharSequence;I)Landroid/widget/Toast;

    move-result-object v0

    invoke-virtual {v0}, Landroid/widget/Toast;->show()V

    .line 692
    return-void

    .line 694
    :cond_1
    new-instance v1, Landroid/content/ComponentName;

    iget-object v3, p0, Lcn/hgz/gongshi/MainActivity$PinRunner;->act:Lcn/hgz/gongshi/MainActivity;

    const-class v4, Lcn/hgz/gongshi/widget/WidgetProvider;

    invoke-direct {v1, v3, v4}, Landroid/content/ComponentName;-><init>(Landroid/content/Context;Ljava/lang/Class;)V

    const/4 v3, 0x0

    invoke-virtual {v0, v1, v3, v3}, Landroid/appwidget/AppWidgetManager;->requestPinAppWidget(Landroid/content/ComponentName;Landroid/os/Bundle;Landroid/app/PendingIntent;)Z
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 698
    goto :goto_0

    .line 696
    :catch_0
    move-exception v0

    .line 697
    iget-object v0, p0, Lcn/hgz/gongshi/MainActivity$PinRunner;->act:Lcn/hgz/gongshi/MainActivity;

    const-string v1, "\u65e0\u6cd5\u81ea\u52a8\u6dfb\u52a0\uff0c\u8bf7\u957f\u6309\u684c\u9762\u624b\u52a8\u6dfb\u52a0"

    invoke-static {v0, v1, v2}, Landroid/widget/Toast;->makeText(Landroid/content/Context;Ljava/lang/CharSequence;I)Landroid/widget/Toast;

    move-result-object v0

    invoke-virtual {v0}, Landroid/widget/Toast;->show()V

    .line 699
    :goto_0
    return-void
.end method
