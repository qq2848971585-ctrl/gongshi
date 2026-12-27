.class Lcn/hgz/gongshi/MainActivity$JsRunner;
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
    name = "JsRunner"
.end annotation


# instance fields
.field private final act:Lcn/hgz/gongshi/MainActivity;

.field private final js:Ljava/lang/String;


# direct methods
.method constructor <init>(Lcn/hgz/gongshi/MainActivity;Ljava/lang/String;)V
    .locals 0

    .line 397
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lcn/hgz/gongshi/MainActivity$JsRunner;->act:Lcn/hgz/gongshi/MainActivity;

    iput-object p2, p0, Lcn/hgz/gongshi/MainActivity$JsRunner;->js:Ljava/lang/String;

    return-void
.end method


# virtual methods
.method public run()V
    .locals 3

    .line 399
    :try_start_0
    iget-object v0, p0, Lcn/hgz/gongshi/MainActivity$JsRunner;->act:Lcn/hgz/gongshi/MainActivity;

    iget-object v0, v0, Lcn/hgz/gongshi/MainActivity;->web:Landroid/webkit/WebView;

    if-eqz v0, :cond_0

    iget-object v0, p0, Lcn/hgz/gongshi/MainActivity$JsRunner;->act:Lcn/hgz/gongshi/MainActivity;

    iget-object v0, v0, Lcn/hgz/gongshi/MainActivity;->web:Landroid/webkit/WebView;

    iget-object v1, p0, Lcn/hgz/gongshi/MainActivity$JsRunner;->js:Ljava/lang/String;

    const/4 v2, 0x0

    invoke-virtual {v0, v1, v2}, Landroid/webkit/WebView;->evaluateJavascript(Ljava/lang/String;Landroid/webkit/ValueCallback;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    goto :goto_0

    :catch_0
    move-exception v0

    .line 400
    :cond_0
    :goto_0
    return-void
.end method
