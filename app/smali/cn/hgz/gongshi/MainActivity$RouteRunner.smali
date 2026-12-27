.class Lcn/hgz/gongshi/MainActivity$RouteRunner;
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
    name = "RouteRunner"
.end annotation


# instance fields
.field private final act:Lcn/hgz/gongshi/MainActivity;

.field private final route:Ljava/lang/String;


# direct methods
.method constructor <init>(Lcn/hgz/gongshi/MainActivity;Ljava/lang/String;)V
    .locals 0

    .line 160
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lcn/hgz/gongshi/MainActivity$RouteRunner;->act:Lcn/hgz/gongshi/MainActivity;

    iput-object p2, p0, Lcn/hgz/gongshi/MainActivity$RouteRunner;->route:Ljava/lang/String;

    return-void
.end method


# virtual methods
.method public run()V
    .locals 4

    .line 163
    :try_start_0
    iget-object v0, p0, Lcn/hgz/gongshi/MainActivity$RouteRunner;->act:Lcn/hgz/gongshi/MainActivity;

    iget-object v0, v0, Lcn/hgz/gongshi/MainActivity;->web:Landroid/webkit/WebView;

    if-nez v0, :cond_0

    return-void

    .line 164
    :cond_0
    iget-object v0, p0, Lcn/hgz/gongshi/MainActivity$RouteRunner;->route:Ljava/lang/String;

    const-string v1, "\'"

    const-string v2, ""

    invoke-virtual {v0, v1, v2}, Ljava/lang/String;->replace(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Ljava/lang/String;

    move-result-object v0

    .line 165
    iget-object v1, p0, Lcn/hgz/gongshi/MainActivity$RouteRunner;->act:Lcn/hgz/gongshi/MainActivity;

    iget-object v1, v1, Lcn/hgz/gongshi/MainActivity;->web:Landroid/webkit/WebView;

    new-instance v2, Ljava/lang/StringBuilder;

    invoke-direct {v2}, Ljava/lang/StringBuilder;-><init>()V

    const-string v3, "window.__route&&window.__route(\'"

    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    const-string v2, "\')"

    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    const/4 v2, 0x0

    invoke-virtual {v1, v0, v2}, Landroid/webkit/WebView;->evaluateJavascript(Ljava/lang/String;Landroid/webkit/ValueCallback;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    goto :goto_0

    .line 167
    :catch_0
    move-exception v0

    :goto_0
    nop

    .line 168
    return-void
.end method
