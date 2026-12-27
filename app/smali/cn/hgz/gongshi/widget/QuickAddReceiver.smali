.class public Lcn/hgz/gongshi/widget/QuickAddReceiver;
.super Landroid/content/BroadcastReceiver;
.source "QuickAddReceiver.java"


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 8
    invoke-direct {p0}, Landroid/content/BroadcastReceiver;-><init>()V

    return-void
.end method


# virtual methods
.method public onReceive(Landroid/content/Context;Landroid/content/Intent;)V
    .locals 6

    .line 11
    const-string v0, "op"

    invoke-virtual {p2, v0}, Landroid/content/Intent;->getStringExtra(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v0

    .line 12
    if-nez v0, :cond_0

    const-string v0, "add"

    .line 13
    :cond_0
    const-string v1, "h"

    const-wide/16 v2, 0x0

    invoke-virtual {p2, v1, v2, v3}, Landroid/content/Intent;->getDoubleExtra(Ljava/lang/String;D)D

    move-result-wide v4

    .line 14
    cmpg-double p2, v4, v2

    if-gtz p2, :cond_1

    const-string p2, "set"

    invoke-virtual {p2, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result p2

    if-nez p2, :cond_1

    return-void

    .line 15
    :cond_1
    invoke-static {}, Lcn/hgz/gongshi/widget/WidgetProvider;->today()Ljava/lang/String;

    move-result-object p2

    .line 16
    invoke-static {p1, v0, p2, v4, v5}, Lcn/hgz/gongshi/widget/WidgetStore;->addPending(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;D)V

    .line 17
    invoke-static {p1, v0, p2, v4, v5}, Lcn/hgz/gongshi/widget/WidgetStore;->optimistic(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;D)V

    .line 18
    invoke-static {p1}, Lcn/hgz/gongshi/widget/WidgetProvider;->refreshAll(Landroid/content/Context;)V

    .line 19
    return-void
.end method
