.class public Lcn/hgz/gongshi/MainActivity;
.super Landroid/app/Activity;
.source "MainActivity.java"


# annotations
.annotation system Ldalvik/annotation/MemberClasses;
    value = {
        Lcn/hgz/gongshi/MainActivity$Chrome;,
        Lcn/hgz/gongshi/MainActivity$PageClient;,
        Lcn/hgz/gongshi/MainActivity$Bridge;,
        Lcn/hgz/gongshi/MainActivity$InsetsWatcher;,
        Lcn/hgz/gongshi/MainActivity$RouteRunner;,
        Lcn/hgz/gongshi/MainActivity$ServerRunner;,
        Lcn/hgz/gongshi/MainActivity$JsRunner;,
        Lcn/hgz/gongshi/MainActivity$ToastRunner;,
        Lcn/hgz/gongshi/MainActivity$BarIcons;,
        Lcn/hgz/gongshi/MainActivity$PinRunner;,
        Lcn/hgz/gongshi/MainActivity$BgRunner;,
        Lcn/hgz/gongshi/MainActivity$NotifyPermRunner;,
        Lcn/hgz/gongshi/MainActivity$PrintRunner;
    }
.end annotation


# static fields
.field static final FIXED_PORT:I = 0x2242

.field private static final REQ_PICK:I = 0x3ef


# instance fields
.field private fileCb:Landroid/webkit/ValueCallback;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Landroid/webkit/ValueCallback<",
            "[",
            "Landroid/net/Uri;",
            ">;"
        }
    .end annotation
.end field

.field insetBottom:F

.field insetIme:F

.field insetTop:F

.field volatile running:Z

.field server:Ljava/net/ServerSocket;

.field web:Landroid/webkit/WebView;


# direct methods
.method public constructor <init>()V
    .locals 1

    .line 44
    invoke-direct {p0}, Landroid/app/Activity;-><init>()V

    .line 48
    const/4 v0, 0x1

    iput-boolean v0, p0, Lcn/hgz/gongshi/MainActivity;->running:Z

    .line 49
    const/4 v0, 0x0

    iput v0, p0, Lcn/hgz/gongshi/MainActivity;->insetTop:F

    iput v0, p0, Lcn/hgz/gongshi/MainActivity;->insetBottom:F

    iput v0, p0, Lcn/hgz/gongshi/MainActivity;->insetIme:F

    return-void
.end method

.method private dispatchShortcut(Landroid/content/Intent;)V
    .locals 6

    .line 146
    if-nez p1, :cond_0

    return-void

    .line 147
    :cond_0
    const-string v0, "route"

    invoke-virtual {p1, v0}, Landroid/content/Intent;->getStringExtra(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v1

    .line 148
    if-eqz v1, :cond_3

    invoke-virtual {v1}, Ljava/lang/String;->length()I

    move-result v2

    if-nez v2, :cond_1

    goto :goto_1

    .line 149
    :cond_1
    invoke-virtual {p1, v0}, Landroid/content/Intent;->removeExtra(Ljava/lang/String;)V

    .line 151
    const/16 p1, 0x960

    const/16 v0, 0xe10

    const/16 v2, 0x384

    const/16 v3, 0x5dc

    filled-new-array {v2, v3, p1, v0}, [I

    move-result-object p1

    .line 152
    const/4 v0, 0x0

    :goto_0
    const/4 v2, 0x4

    if-ge v0, v2, :cond_2

    .line 153
    iget-object v2, p0, Lcn/hgz/gongshi/MainActivity;->web:Landroid/webkit/WebView;

    new-instance v3, Lcn/hgz/gongshi/MainActivity$RouteRunner;

    invoke-direct {v3, p0, v1}, Lcn/hgz/gongshi/MainActivity$RouteRunner;-><init>(Lcn/hgz/gongshi/MainActivity;Ljava/lang/String;)V

    aget v4, p1, v0

    int-to-long v4, v4

    invoke-virtual {v2, v3, v4, v5}, Landroid/webkit/WebView;->postDelayed(Ljava/lang/Runnable;J)Z

    .line 152
    add-int/lit8 v0, v0, 0x1

    goto :goto_0

    .line 155
    :cond_2
    return-void

    .line 148
    :cond_3
    :goto_1
    return-void
.end method

.method static mime(Ljava/lang/String;)Ljava/lang/String;
    .locals 1

    .line 261
    const-string v0, ".html"

    invoke-virtual {p0, v0}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z

    move-result v0

    if-eqz v0, :cond_0

    const-string p0, "text/html; charset=utf-8"

    return-object p0

    .line 262
    :cond_0
    const-string v0, ".json"

    invoke-virtual {p0, v0}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z

    move-result v0

    if-eqz v0, :cond_1

    const-string p0, "application/json; charset=utf-8"

    return-object p0

    .line 263
    :cond_1
    const-string v0, ".js"

    invoke-virtual {p0, v0}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z

    move-result v0

    if-eqz v0, :cond_2

    const-string p0, "application/javascript; charset=utf-8"

    return-object p0

    .line 264
    :cond_2
    const-string v0, ".css"

    invoke-virtual {p0, v0}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z

    move-result v0

    if-eqz v0, :cond_3

    const-string p0, "text/css; charset=utf-8"

    return-object p0

    .line 265
    :cond_3
    const-string v0, ".svg"

    invoke-virtual {p0, v0}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z

    move-result v0

    if-eqz v0, :cond_4

    const-string p0, "image/svg+xml"

    return-object p0

    .line 266
    :cond_4
    const-string v0, ".png"

    invoke-virtual {p0, v0}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z

    move-result p0

    if-eqz p0, :cond_5

    const-string p0, "image/png"

    return-object p0

    .line 267
    :cond_5
    const-string p0, "application/octet-stream"

    return-object p0
.end method


# virtual methods
.method protected onActivityResult(IILandroid/content/Intent;)V
    .locals 3

    .line 631
    const/16 v0, 0x3ef

    if-ne p1, v0, :cond_4

    .line 632
    nop

    .line 633
    const/4 p1, -0x1

    const/4 v0, 0x0

    if-ne p2, p1, :cond_2

    if-eqz p3, :cond_2

    .line 634
    invoke-virtual {p3}, Landroid/content/Intent;->getClipData()Landroid/content/ClipData;

    move-result-object p1

    const/4 p2, 0x0

    if-eqz p1, :cond_1

    .line 635
    invoke-virtual {p3}, Landroid/content/Intent;->getClipData()Landroid/content/ClipData;

    move-result-object p1

    invoke-virtual {p1}, Landroid/content/ClipData;->getItemCount()I

    move-result p1

    .line 636
    new-array v1, p1, [Landroid/net/Uri;

    .line 637
    nop

    :goto_0
    if-ge p2, p1, :cond_0

    invoke-virtual {p3}, Landroid/content/Intent;->getClipData()Landroid/content/ClipData;

    move-result-object v2

    invoke-virtual {v2, p2}, Landroid/content/ClipData;->getItemAt(I)Landroid/content/ClipData$Item;

    move-result-object v2

    invoke-virtual {v2}, Landroid/content/ClipData$Item;->getUri()Landroid/net/Uri;

    move-result-object v2

    aput-object v2, v1, p2

    add-int/lit8 p2, p2, 0x1

    goto :goto_0

    .line 638
    :cond_0
    goto :goto_1

    :cond_1
    invoke-virtual {p3}, Landroid/content/Intent;->getData()Landroid/net/Uri;

    move-result-object p1

    if-eqz p1, :cond_2

    .line 639
    const/4 p1, 0x1

    new-array v1, p1, [Landroid/net/Uri;

    invoke-virtual {p3}, Landroid/content/Intent;->getData()Landroid/net/Uri;

    move-result-object p1

    aput-object p1, v1, p2

    goto :goto_1

    .line 642
    :cond_2
    move-object v1, v0

    :goto_1
    iget-object p1, p0, Lcn/hgz/gongshi/MainActivity;->fileCb:Landroid/webkit/ValueCallback;

    if-eqz p1, :cond_3

    .line 643
    invoke-interface {p1, v1}, Landroid/webkit/ValueCallback;->onReceiveValue(Ljava/lang/Object;)V

    .line 644
    iput-object v0, p0, Lcn/hgz/gongshi/MainActivity;->fileCb:Landroid/webkit/ValueCallback;

    .line 646
    :cond_3
    return-void

    .line 648
    :cond_4
    invoke-super {p0, p1, p2, p3}, Landroid/app/Activity;->onActivityResult(IILandroid/content/Intent;)V

    .line 649
    return-void
.end method

.method public onBackPressed()V
    .locals 1

    .line 331
    iget-object v0, p0, Lcn/hgz/gongshi/MainActivity;->web:Landroid/webkit/WebView;

    if-eqz v0, :cond_0

    invoke-virtual {v0}, Landroid/webkit/WebView;->canGoBack()Z

    move-result v0

    if-eqz v0, :cond_0

    iget-object v0, p0, Lcn/hgz/gongshi/MainActivity;->web:Landroid/webkit/WebView;

    invoke-virtual {v0}, Landroid/webkit/WebView;->goBack()V

    goto :goto_0

    .line 332
    :cond_0
    invoke-super {p0}, Landroid/app/Activity;->onBackPressed()V

    .line 333
    :goto_0
    return-void
.end method

.method public onConfigurationChanged(Landroid/content/res/Configuration;)V
    .locals 3

    .line 299
    invoke-super {p0, p1}, Landroid/app/Activity;->onConfigurationChanged(Landroid/content/res/Configuration;)V

    .line 300
    iget p1, p1, Landroid/content/res/Configuration;->uiMode:I

    and-int/lit8 p1, p1, 0x30

    const/16 v0, 0x20

    if-ne p1, v0, :cond_0

    const/4 p1, 0x1

    goto :goto_0

    :cond_0
    const/4 p1, 0x0

    .line 302
    :goto_0
    if-eqz p1, :cond_1

    const v0, -0xe9edf1

    goto :goto_1

    :cond_1
    const v0, -0x4080e

    .line 304
    :goto_1
    :try_start_0
    invoke-virtual {p0}, Lcn/hgz/gongshi/MainActivity;->getWindow()Landroid/view/Window;

    move-result-object v1

    new-instance v2, Landroid/graphics/drawable/ColorDrawable;

    invoke-direct {v2, v0}, Landroid/graphics/drawable/ColorDrawable;-><init>(I)V

    invoke-virtual {v1, v2}, Landroid/view/Window;->setBackgroundDrawable(Landroid/graphics/drawable/Drawable;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    goto :goto_2

    .line 305
    :catch_0
    move-exception v1

    :goto_2
    nop

    .line 306
    iget-object v1, p0, Lcn/hgz/gongshi/MainActivity;->web:Landroid/webkit/WebView;

    if-eqz v1, :cond_2

    .line 308
    :try_start_1
    invoke-virtual {v1, v0}, Landroid/webkit/WebView;->setBackgroundColor(I)V

    .line 309
    iget-object v0, p0, Lcn/hgz/gongshi/MainActivity;->web:Landroid/webkit/WebView;

    new-instance v1, Ljava/lang/StringBuilder;

    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    const-string v2, "window.__sysTheme&&window.__sysTheme("

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1, p1}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    move-result-object p1

    const-string v1, ")"

    invoke-virtual {p1, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    const/4 v1, 0x0

    invoke-virtual {v0, p1, v1}, Landroid/webkit/WebView;->evaluateJavascript(Ljava/lang/String;Landroid/webkit/ValueCallback;)V
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_1

    goto :goto_3

    .line 310
    :catch_1
    move-exception p1

    :goto_3
    nop

    .line 312
    :cond_2
    return-void
.end method

.method protected onCreate(Landroid/os/Bundle;)V
    .locals 10

    .line 53
    invoke-super {p0, p1}, Landroid/app/Activity;->onCreate(Landroid/os/Bundle;)V

    .line 56
    invoke-virtual {p0}, Lcn/hgz/gongshi/MainActivity;->getWindow()Landroid/view/Window;

    move-result-object p1

    .line 57
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    const/16 v1, 0x1e

    const/4 v2, 0x0

    if-lt v0, v1, :cond_0

    .line 58
    invoke-virtual {p1, v2}, Landroid/view/Window;->setDecorFitsSystemWindows(Z)V

    goto :goto_0

    .line 60
    :cond_0
    invoke-virtual {p1}, Landroid/view/Window;->getDecorView()Landroid/view/View;

    move-result-object v0

    const/16 v1, 0x700

    invoke-virtual {v0, v1}, Landroid/view/View;->setSystemUiVisibility(I)V

    .line 65
    :goto_0
    nop

    .line 66
    invoke-virtual {p1, v2}, Landroid/view/Window;->setStatusBarColor(I)V

    .line 67
    invoke-virtual {p1, v2}, Landroid/view/Window;->setNavigationBarColor(I)V

    .line 69
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    const/16 v1, 0x1d

    if-lt v0, v1, :cond_1

    .line 70
    invoke-virtual {p1, v2}, Landroid/view/Window;->setNavigationBarDividerColor(I)V

    .line 71
    invoke-virtual {p1, v2}, Landroid/view/Window;->setStatusBarContrastEnforced(Z)V

    .line 72
    invoke-virtual {p1, v2}, Landroid/view/Window;->setNavigationBarContrastEnforced(Z)V

    .line 74
    :cond_1
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    const/16 v1, 0x17

    if-lt v0, v1, :cond_2

    .line 75
    invoke-virtual {p1}, Landroid/view/Window;->getDecorView()Landroid/view/View;

    move-result-object v0

    .line 76
    invoke-virtual {p1}, Landroid/view/Window;->getDecorView()Landroid/view/View;

    move-result-object v1

    invoke-virtual {v1}, Landroid/view/View;->getSystemUiVisibility()I

    move-result v1

    or-int/lit16 v1, v1, 0x2000

    .line 75
    invoke-virtual {v0, v1}, Landroid/view/View;->setSystemUiVisibility(I)V

    .line 78
    :cond_2
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    const/16 v1, 0x1a

    if-lt v0, v1, :cond_3

    .line 79
    invoke-virtual {p1}, Landroid/view/Window;->getDecorView()Landroid/view/View;

    move-result-object v0

    .line 80
    invoke-virtual {p1}, Landroid/view/Window;->getDecorView()Landroid/view/View;

    move-result-object v1

    invoke-virtual {v1}, Landroid/view/View;->getSystemUiVisibility()I

    move-result v1

    or-int/lit8 v1, v1, 0x10

    .line 79
    invoke-virtual {v0, v1}, Landroid/view/View;->setSystemUiVisibility(I)V

    .line 82
    :cond_3
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    const/16 v1, 0x1c

    const/4 v3, 0x1

    if-lt v0, v1, :cond_4

    .line 83
    invoke-virtual {p1}, Landroid/view/Window;->getAttributes()Landroid/view/WindowManager$LayoutParams;

    move-result-object v0

    .line 84
    iput v3, v0, Landroid/view/WindowManager$LayoutParams;->layoutInDisplayCutoutMode:I

    .line 85
    invoke-virtual {p1, v0}, Landroid/view/Window;->setAttributes(Landroid/view/WindowManager$LayoutParams;)V

    .line 87
    :cond_4
    new-instance v0, Landroid/graphics/drawable/ColorDrawable;

    const v1, -0x4080e

    invoke-direct {v0, v1}, Landroid/graphics/drawable/ColorDrawable;-><init>(I)V

    invoke-virtual {p1, v0}, Landroid/view/Window;->setBackgroundDrawable(Landroid/graphics/drawable/Drawable;)V

    .line 89
    new-instance p1, Landroid/webkit/WebView;

    invoke-direct {p1, p0}, Landroid/webkit/WebView;-><init>(Landroid/content/Context;)V

    iput-object p1, p0, Lcn/hgz/gongshi/MainActivity;->web:Landroid/webkit/WebView;

    .line 90
    invoke-virtual {p1}, Landroid/webkit/WebView;->getSettings()Landroid/webkit/WebSettings;

    move-result-object p1

    .line 91
    invoke-virtual {p1, v3}, Landroid/webkit/WebSettings;->setJavaScriptEnabled(Z)V

    .line 92
    invoke-virtual {p1, v3}, Landroid/webkit/WebSettings;->setDomStorageEnabled(Z)V

    .line 93
    invoke-virtual {p1, v3}, Landroid/webkit/WebSettings;->setDatabaseEnabled(Z)V

    .line 94
    invoke-virtual {p1, v2}, Landroid/webkit/WebSettings;->setAllowFileAccess(Z)V

    .line 95
    invoke-virtual {p1, v2}, Landroid/webkit/WebSettings;->setAllowContentAccess(Z)V

    .line 96
    invoke-virtual {p1, v2}, Landroid/webkit/WebSettings;->setSupportZoom(Z)V

    .line 97
    invoke-virtual {p1, v2}, Landroid/webkit/WebSettings;->setBuiltInZoomControls(Z)V

    .line 98
    invoke-virtual {p1, v2}, Landroid/webkit/WebSettings;->setDisplayZoomControls(Z)V

    .line 99
    const/16 v0, 0x64

    invoke-virtual {p1, v0}, Landroid/webkit/WebSettings;->setTextZoom(I)V

    .line 100
    const/4 v0, 0x2

    invoke-virtual {p1, v0}, Landroid/webkit/WebSettings;->setCacheMode(I)V

    .line 101
    iget-object p1, p0, Lcn/hgz/gongshi/MainActivity;->web:Landroid/webkit/WebView;

    const v0, -0xebeff0

    invoke-virtual {p1, v0}, Landroid/webkit/WebView;->setBackgroundColor(I)V

    .line 103
    :try_start_0
    invoke-virtual {p0}, Lcn/hgz/gongshi/MainActivity;->getWindow()Landroid/view/Window;

    move-result-object p1

    new-instance v1, Landroid/graphics/drawable/ColorDrawable;

    invoke-direct {v1, v0}, Landroid/graphics/drawable/ColorDrawable;-><init>(I)V

    invoke-virtual {p1, v1}, Landroid/view/Window;->setBackgroundDrawable(Landroid/graphics/drawable/Drawable;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    goto :goto_1

    .line 104
    :catch_0
    move-exception p1

    :goto_1
    nop

    .line 105
    iget-object p1, p0, Lcn/hgz/gongshi/MainActivity;->web:Landroid/webkit/WebView;

    new-instance v0, Lcn/hgz/gongshi/MainActivity$Chrome;

    invoke-direct {v0, p0}, Lcn/hgz/gongshi/MainActivity$Chrome;-><init>(Lcn/hgz/gongshi/MainActivity;)V

    invoke-virtual {p1, v0}, Landroid/webkit/WebView;->setWebChromeClient(Landroid/webkit/WebChromeClient;)V

    .line 106
    iget-object p1, p0, Lcn/hgz/gongshi/MainActivity;->web:Landroid/webkit/WebView;

    new-instance v0, Lcn/hgz/gongshi/MainActivity$PageClient;

    invoke-direct {v0, p0}, Lcn/hgz/gongshi/MainActivity$PageClient;-><init>(Lcn/hgz/gongshi/MainActivity;)V

    invoke-virtual {p1, v0}, Landroid/webkit/WebView;->setWebViewClient(Landroid/webkit/WebViewClient;)V

    .line 107
    iget-object p1, p0, Lcn/hgz/gongshi/MainActivity;->web:Landroid/webkit/WebView;

    new-instance v0, Lcn/hgz/gongshi/MainActivity$Bridge;

    invoke-direct {v0, p0}, Lcn/hgz/gongshi/MainActivity$Bridge;-><init>(Lcn/hgz/gongshi/MainActivity;)V

    const-string v1, "AndroidBridge"

    invoke-virtual {p1, v0, v1}, Landroid/webkit/WebView;->addJavascriptInterface(Ljava/lang/Object;Ljava/lang/String;)V

    .line 108
    iget-object p1, p0, Lcn/hgz/gongshi/MainActivity;->web:Landroid/webkit/WebView;

    new-instance v0, Lcn/hgz/gongshi/MainActivity$InsetsWatcher;

    invoke-direct {v0, p0}, Lcn/hgz/gongshi/MainActivity$InsetsWatcher;-><init>(Lcn/hgz/gongshi/MainActivity;)V

    invoke-virtual {p1, v0}, Landroid/webkit/WebView;->setOnApplyWindowInsetsListener(Landroid/view/View$OnApplyWindowInsetsListener;)V

    .line 109
    iget-object p1, p0, Lcn/hgz/gongshi/MainActivity;->web:Landroid/webkit/WebView;

    invoke-virtual {p0, p1}, Lcn/hgz/gongshi/MainActivity;->setContentView(Landroid/view/View;)V

    .line 110
    iget-object p1, p0, Lcn/hgz/gongshi/MainActivity;->web:Landroid/webkit/WebView;

    invoke-virtual {p1}, Landroid/webkit/WebView;->requestApplyInsets()V

    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    const/16 v1, 0x18

    if-lt v0, v1, :cond_glass_skip

    invoke-static {p0, p1}, Lcn/hgz/gongshi/glassnav/GlassNav;->install(Landroid/app/Activity;Landroid/webkit/WebView;)Z

    :cond_glass_skip
    .line 113
    :try_start_1
    invoke-static {p0}, Lcn/hgz/gongshi/widget/RefreshReceiver;->scheduleMidnight(Landroid/content/Context;)V

    .line 114
    invoke-static {p0}, Lcn/hgz/gongshi/widget/RefreshJobService;->ensureScheduled(Landroid/content/Context;)V

    invoke-static {p0}, Lcn/hgz/gongshi/widget/RemindService;->ensureChannel(Landroid/content/Context;)V
    :try_end_1
    .catch Ljava/lang/Throwable; {:try_start_1 .. :try_end_1} :catch_1

    goto :goto_2

    .line 115
    :catch_1
    move-exception p1

    :goto_2
    nop

    .line 120
    :try_start_2
    invoke-virtual {p0}, Lcn/hgz/gongshi/MainActivity;->startServer()I

    move-result p1

    .line 121
    iget-object v0, p0, Lcn/hgz/gongshi/MainActivity;->web:Landroid/webkit/WebView;

    new-instance v1, Ljava/lang/StringBuilder;

    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    const-string v2, "http://127.0.0.1:"

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1, p1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    move-result-object p1

    const-string v1, "/index.html"

    invoke-virtual {p1, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    invoke-virtual {v0, p1}, Landroid/webkit/WebView;->loadUrl(Ljava/lang/String;)V
    :try_end_2
    .catch Ljava/io/IOException; {:try_start_2 .. :try_end_2} :catch_2

    .line 133
    goto :goto_3

    .line 122
    :catch_2
    move-exception p1

    .line 123
    new-instance v0, Ljava/lang/StringBuilder;

    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    const-string v1, "loopback server failed: "

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    const-string v1, "gongshi"

    invoke-static {v1, v0, p1}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 126
    :try_start_3
    const-string p1, "index.html"

    invoke-virtual {p0, p1}, Lcn/hgz/gongshi/MainActivity;->readAsset(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v6

    .line 127
    iget-object v4, p0, Lcn/hgz/gongshi/MainActivity;->web:Landroid/webkit/WebView;

    const-string v5, "http://127.0.0.1:8770/"

    const-string v7, "text/html; charset=utf-8"

    const-string v8, "utf-8"

    const/4 v9, 0x0

    invoke-virtual/range {v4 .. v9}, Landroid/webkit/WebView;->loadDataWithBaseURL(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V
    :try_end_3
    .catch Ljava/io/IOException; {:try_start_3 .. :try_end_3} :catch_3

    .line 132
    goto :goto_3

    .line 129
    :catch_3
    move-exception p1

    .line 130
    new-instance v0, Ljava/lang/StringBuilder;

    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    const-string v1, "\u542f\u52a8\u5931\u8d25\uff1a"

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    move-result-object p1

    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    invoke-static {p0, p1, v3}, Landroid/widget/Toast;->makeText(Landroid/content/Context;Ljava/lang/CharSequence;I)Landroid/widget/Toast;

    move-result-object p1

    invoke-virtual {p1}, Landroid/widget/Toast;->show()V

    .line 131
    invoke-virtual {p0}, Lcn/hgz/gongshi/MainActivity;->finish()V

    .line 134
    :goto_3
    invoke-virtual {p0}, Lcn/hgz/gongshi/MainActivity;->getIntent()Landroid/content/Intent;

    move-result-object p1

    invoke-direct {p0, p1}, Lcn/hgz/gongshi/MainActivity;->dispatchShortcut(Landroid/content/Intent;)V

    .line 135
    return-void
.end method

.method protected onDestroy()V
    .locals 2

    .line 337
    const/4 v0, 0x0

    iput-boolean v0, p0, Lcn/hgz/gongshi/MainActivity;->running:Z

    .line 338
    :try_start_0
    iget-object v0, p0, Lcn/hgz/gongshi/MainActivity;->server:Ljava/net/ServerSocket;

    if-eqz v0, :cond_0

    invoke-virtual {v0}, Ljava/net/ServerSocket;->close()V
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    goto :goto_0

    :catch_0
    move-exception v0

    .line 339
    :cond_0
    :goto_0
    iget-object v0, p0, Lcn/hgz/gongshi/MainActivity;->web:Landroid/webkit/WebView;

    if-eqz v0, :cond_1

    .line 340
    const-string v1, "AndroidBridge"

    invoke-virtual {v0, v1}, Landroid/webkit/WebView;->removeJavascriptInterface(Ljava/lang/String;)V

    .line 341
    iget-object v0, p0, Lcn/hgz/gongshi/MainActivity;->web:Landroid/webkit/WebView;

    invoke-virtual {v0}, Landroid/webkit/WebView;->destroy()V

    .line 343
    :cond_1
    invoke-super {p0}, Landroid/app/Activity;->onDestroy()V

    .line 344
    return-void
.end method

.method protected onNewIntent(Landroid/content/Intent;)V
    .locals 0

    .line 140
    invoke-super {p0, p1}, Landroid/app/Activity;->onNewIntent(Landroid/content/Intent;)V

    .line 141
    invoke-virtual {p0, p1}, Lcn/hgz/gongshi/MainActivity;->setIntent(Landroid/content/Intent;)V

    .line 142
    invoke-direct {p0, p1}, Lcn/hgz/gongshi/MainActivity;->dispatchShortcut(Landroid/content/Intent;)V

    .line 143
    return-void
.end method

.method protected onResume()V
    .locals 3

    .line 316
    invoke-super {p0}, Landroid/app/Activity;->onResume()V

    .line 318
    iget-object v0, p0, Lcn/hgz/gongshi/MainActivity;->web:Landroid/webkit/WebView;

    if-eqz v0, :cond_0

    .line 320
    :try_start_0
    const-string v1, "window.__applyQuick&&window.__applyQuick();window.__onResume&&window.__onResume()"

    const/4 v2, 0x0

    invoke-virtual {v0, v1, v2}, Landroid/webkit/WebView;->evaluateJavascript(Ljava/lang/String;Landroid/webkit/ValueCallback;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    goto :goto_0

    .line 322
    :catch_0
    move-exception v0

    :goto_0
    nop

    .line 325
    :cond_0
    :try_start_1
    invoke-static {p0}, Lcn/hgz/gongshi/widget/WidgetProvider;->refreshAll(Landroid/content/Context;)V
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_1

    goto :goto_1

    :catch_1
    move-exception v0

    .line 326
    :goto_1
    :try_start_2
    invoke-static {p0}, Lcn/hgz/gongshi/widget/RemindService;->maybeNotify(Landroid/content/Context;)V
    :try_end_2
    .catch Ljava/lang/Throwable; {:try_start_2 .. :try_end_2} :catch_2

    goto :goto_2

    :catch_2
    move-exception v0

    .line 327
    :goto_2
    return-void
.end method

.method openFilePicker(Landroid/webkit/ValueCallback;Landroid/webkit/WebChromeClient$FileChooserParams;)Z
    .locals 1
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "(",
            "Landroid/webkit/ValueCallback<",
            "[",
            "Landroid/net/Uri;",
            ">;",
            "Landroid/webkit/WebChromeClient$FileChooserParams;",
            ")Z"
        }
    .end annotation

    .line 611
    iget-object p2, p0, Lcn/hgz/gongshi/MainActivity;->fileCb:Landroid/webkit/ValueCallback;

    const/4 v0, 0x0

    if-eqz p2, :cond_0

    .line 612
    :try_start_0
    invoke-interface {p2, v0}, Landroid/webkit/ValueCallback;->onReceiveValue(Ljava/lang/Object;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    goto :goto_0

    :catch_0
    move-exception p2

    .line 613
    :goto_0
    iput-object v0, p0, Lcn/hgz/gongshi/MainActivity;->fileCb:Landroid/webkit/ValueCallback;

    .line 615
    :cond_0
    iput-object p1, p0, Lcn/hgz/gongshi/MainActivity;->fileCb:Landroid/webkit/ValueCallback;

    .line 617
    :try_start_1
    new-instance p1, Landroid/content/Intent;

    const-string p2, "android.intent.action.GET_CONTENT"

    invoke-direct {p1, p2}, Landroid/content/Intent;-><init>(Ljava/lang/String;)V

    .line 618
    const-string p2, "android.intent.category.OPENABLE"

    invoke-virtual {p1, p2}, Landroid/content/Intent;->addCategory(Ljava/lang/String;)Landroid/content/Intent;

    .line 619
    const-string p2, "*/*"

    invoke-virtual {p1, p2}, Landroid/content/Intent;->setType(Ljava/lang/String;)Landroid/content/Intent;

    .line 620
    const-string p2, "\u9009\u62e9\u6587\u4ef6"

    invoke-static {p1, p2}, Landroid/content/Intent;->createChooser(Landroid/content/Intent;Ljava/lang/CharSequence;)Landroid/content/Intent;

    move-result-object p1

    const/16 p2, 0x3ef

    invoke-virtual {p0, p1, p2}, Lcn/hgz/gongshi/MainActivity;->startActivityForResult(Landroid/content/Intent;I)V
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_1

    .line 621
    const/4 p1, 0x1

    return p1

    .line 622
    :catch_1
    move-exception p1

    .line 623
    iput-object v0, p0, Lcn/hgz/gongshi/MainActivity;->fileCb:Landroid/webkit/ValueCallback;

    .line 624
    const-string p1, "\u6253\u4e0d\u5f00\u6587\u4ef6\u9009\u62e9\u5668"

    const/4 p2, 0x0

    invoke-static {p0, p1, p2}, Landroid/widget/Toast;->makeText(Landroid/content/Context;Ljava/lang/CharSequence;I)Landroid/widget/Toast;

    move-result-object p1

    invoke-virtual {p1}, Landroid/widget/Toast;->show()V

    .line 625
    return p2
.end method

.method pushInsets()V
    .locals 3

    .line 245
    iget-object v0, p0, Lcn/hgz/gongshi/MainActivity;->web:Landroid/webkit/WebView;

    if-nez v0, :cond_0

    return-void

    .line 246
    :cond_0
    new-instance v0, Ljava/lang/StringBuilder;

    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    const-string v1, "window.__ins&&window.__ins("

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    iget v1, p0, Lcn/hgz/gongshi/MainActivity;->insetTop:F

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(F)Ljava/lang/StringBuilder;

    move-result-object v0

    const-string v1, ","

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    iget v2, p0, Lcn/hgz/gongshi/MainActivity;->insetBottom:F

    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(F)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    iget v1, p0, Lcn/hgz/gongshi/MainActivity;->insetIme:F

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(F)Ljava/lang/StringBuilder;

    move-result-object v0

    const-string v1, ")"

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    .line 247
    new-instance v1, Lcn/hgz/gongshi/MainActivity$JsRunner;

    invoke-direct {v1, p0, v0}, Lcn/hgz/gongshi/MainActivity$JsRunner;-><init>(Lcn/hgz/gongshi/MainActivity;Ljava/lang/String;)V

    invoke-virtual {p0, v1}, Lcn/hgz/gongshi/MainActivity;->runOnUiThread(Ljava/lang/Runnable;)V

    .line 248
    return-void
.end method

.method readAsset(Ljava/lang/String;)Ljava/lang/String;
    .locals 4
    .annotation system Ldalvik/annotation/Throws;
        value = {
            Ljava/io/IOException;
        }
    .end annotation

    .line 251
    invoke-virtual {p0}, Lcn/hgz/gongshi/MainActivity;->getAssets()Landroid/content/res/AssetManager;

    move-result-object v0

    invoke-virtual {v0, p1}, Landroid/content/res/AssetManager;->open(Ljava/lang/String;)Ljava/io/InputStream;

    move-result-object p1

    .line 252
    new-instance v0, Ljava/io/ByteArrayOutputStream;

    invoke-direct {v0}, Ljava/io/ByteArrayOutputStream;-><init>()V

    .line 253
    const/16 v1, 0x4000

    new-array v1, v1, [B

    .line 255
    :goto_0
    invoke-virtual {p1, v1}, Ljava/io/InputStream;->read([B)I

    move-result v2

    if-lez v2, :cond_0

    const/4 v3, 0x0

    invoke-virtual {v0, v1, v3, v2}, Ljava/io/ByteArrayOutputStream;->write([BII)V

    goto :goto_0

    .line 256
    :cond_0
    invoke-virtual {p1}, Ljava/io/InputStream;->close()V

    .line 257
    new-instance p1, Ljava/lang/String;

    invoke-virtual {v0}, Ljava/io/ByteArrayOutputStream;->toByteArray()[B

    move-result-object v0

    sget-object v1, Ljava/nio/charset/StandardCharsets;->UTF_8:Ljava/nio/charset/Charset;

    invoke-direct {p1, v0, v1}, Ljava/lang/String;-><init>([BLjava/nio/charset/Charset;)V

    return-object p1
.end method

.method saveBytes(Ljava/lang/String;Ljava/lang/String;[B)V
    .locals 2
    .annotation system Ldalvik/annotation/Throws;
        value = {
            Ljava/lang/Exception;
        }
    .end annotation

    .line 275
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    const/16 v1, 0x1d

    if-lt v0, v1, :cond_1

    .line 276
    new-instance v0, Landroid/content/ContentValues;

    invoke-direct {v0}, Landroid/content/ContentValues;-><init>()V

    .line 277
    const-string v1, "_display_name"

    invoke-virtual {v0, v1, p1}, Landroid/content/ContentValues;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 278
    const-string p1, "mime_type"

    invoke-virtual {v0, p1, p2}, Landroid/content/ContentValues;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 279
    const/4 p1, 0x1

    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object p1

    const-string p2, "is_pending"

    invoke-virtual {v0, p2, p1}, Landroid/content/ContentValues;->put(Ljava/lang/String;Ljava/lang/Integer;)V

    .line 280
    invoke-virtual {p0}, Lcn/hgz/gongshi/MainActivity;->getContentResolver()Landroid/content/ContentResolver;

    move-result-object p1

    sget-object v1, Landroid/provider/MediaStore$Downloads;->EXTERNAL_CONTENT_URI:Landroid/net/Uri;

    invoke-virtual {p1, v1, v0}, Landroid/content/ContentResolver;->insert(Landroid/net/Uri;Landroid/content/ContentValues;)Landroid/net/Uri;

    move-result-object p1

    .line 281
    if-eqz p1, :cond_0

    .line 282
    invoke-virtual {p0}, Lcn/hgz/gongshi/MainActivity;->getContentResolver()Landroid/content/ContentResolver;

    move-result-object v1

    invoke-virtual {v1, p1}, Landroid/content/ContentResolver;->openOutputStream(Landroid/net/Uri;)Ljava/io/OutputStream;

    move-result-object v1

    .line 283
    invoke-virtual {v1, p3}, Ljava/io/OutputStream;->write([B)V

    .line 284
    invoke-virtual {v1}, Ljava/io/OutputStream;->close()V

    .line 285
    invoke-virtual {v0}, Landroid/content/ContentValues;->clear()V

    .line 286
    const/4 p3, 0x0

    invoke-static {p3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object p3

    invoke-virtual {v0, p2, p3}, Landroid/content/ContentValues;->put(Ljava/lang/String;Ljava/lang/Integer;)V

    .line 287
    invoke-virtual {p0}, Lcn/hgz/gongshi/MainActivity;->getContentResolver()Landroid/content/ContentResolver;

    move-result-object p2

    const/4 p3, 0x0

    invoke-virtual {p2, p1, v0, p3, p3}, Landroid/content/ContentResolver;->update(Landroid/net/Uri;Landroid/content/ContentValues;Ljava/lang/String;[Ljava/lang/String;)I

    .line 288
    goto :goto_0

    .line 281
    :cond_0
    new-instance p1, Ljava/io/IOException;

    const-string p2, "\u65e0\u6cd5\u521b\u5efa\u4e0b\u8f7d\u9879"

    invoke-direct {p1, p2}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    throw p1

    .line 289
    :cond_1
    sget-object p2, Landroid/os/Environment;->DIRECTORY_DOWNLOADS:Ljava/lang/String;

    invoke-static {p2}, Landroid/os/Environment;->getExternalStoragePublicDirectory(Ljava/lang/String;)Ljava/io/File;

    move-result-object p2

    .line 290
    invoke-virtual {p2}, Ljava/io/File;->exists()Z

    move-result v0

    if-nez v0, :cond_2

    invoke-virtual {p2}, Ljava/io/File;->mkdirs()Z

    .line 291
    :cond_2
    new-instance v0, Ljava/io/FileOutputStream;

    new-instance v1, Ljava/io/File;

    invoke-direct {v1, p2, p1}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    invoke-direct {v0, v1}, Ljava/io/FileOutputStream;-><init>(Ljava/io/File;)V

    .line 292
    invoke-virtual {v0, p3}, Ljava/io/FileOutputStream;->write([B)V

    .line 293
    invoke-virtual {v0}, Ljava/io/FileOutputStream;->close()V

    .line 295
    :goto_0
    return-void
.end method

.method saveText(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V
    .locals 1
    .annotation system Ldalvik/annotation/Throws;
        value = {
            Ljava/lang/Exception;
        }
    .end annotation

    .line 271
    sget-object v0, Ljava/nio/charset/StandardCharsets;->UTF_8:Ljava/nio/charset/Charset;

    invoke-virtual {p3, v0}, Ljava/lang/String;->getBytes(Ljava/nio/charset/Charset;)[B

    move-result-object p3

    invoke-virtual {p0, p1, p2, p3}, Lcn/hgz/gongshi/MainActivity;->saveBytes(Ljava/lang/String;Ljava/lang/String;[B)V

    .line 272
    return-void
.end method

.method serve(Ljava/net/Socket;)V
    .locals 7
    .annotation system Ldalvik/annotation/Throws;
        value = {
            Ljava/io/IOException;
        }
    .end annotation

    .line 202
    const/16 v0, 0x1f40

    invoke-virtual {p1, v0}, Ljava/net/Socket;->setSoTimeout(I)V

    .line 203
    new-instance v0, Ljava/io/BufferedReader;

    new-instance v1, Ljava/io/InputStreamReader;

    invoke-virtual {p1}, Ljava/net/Socket;->getInputStream()Ljava/io/InputStream;

    move-result-object v2

    sget-object v3, Ljava/nio/charset/StandardCharsets;->UTF_8:Ljava/nio/charset/Charset;

    invoke-direct {v1, v2, v3}, Ljava/io/InputStreamReader;-><init>(Ljava/io/InputStream;Ljava/nio/charset/Charset;)V

    invoke-direct {v0, v1}, Ljava/io/BufferedReader;-><init>(Ljava/io/Reader;)V

    .line 204
    invoke-virtual {v0}, Ljava/io/BufferedReader;->readLine()Ljava/lang/String;

    move-result-object v1

    .line 205
    if-nez v1, :cond_0

    return-void

    .line 207
    :cond_0
    :goto_0
    invoke-virtual {v0}, Ljava/io/BufferedReader;->readLine()Ljava/lang/String;

    move-result-object v2

    if-eqz v2, :cond_1

    invoke-virtual {v2}, Ljava/lang/String;->length()I

    move-result v2

    if-lez v2, :cond_1

    goto :goto_0

    .line 211
    :cond_1
    nop

    .line 212
    const-string v0, " "

    invoke-virtual {v1, v0}, Ljava/lang/String;->split(Ljava/lang/String;)[Ljava/lang/String;

    move-result-object v0

    .line 213
    array-length v1, v0

    const/4 v2, 0x2

    const/4 v3, 0x1

    if-lt v1, v2, :cond_2

    aget-object v0, v0, v3

    goto :goto_1

    :cond_2
    const-string v0, "/index.html"

    .line 214
    :goto_1
    const/16 v1, 0x3f

    invoke-virtual {v0, v1}, Ljava/lang/String;->indexOf(I)I

    move-result v1

    .line 215
    const/4 v2, 0x0

    if-ltz v1, :cond_3

    invoke-virtual {v0, v2, v1}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    move-result-object v0

    .line 216
    :cond_3
    const-string v1, "/"

    invoke-virtual {v0, v1}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    move-result v1

    if-eqz v1, :cond_4

    invoke-virtual {v0, v3}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    move-result-object v0

    .line 217
    :cond_4
    invoke-virtual {v0}, Ljava/lang/String;->length()I

    move-result v1

    if-nez v1, :cond_5

    const-string v0, "index.html"

    .line 220
    :cond_5
    nop

    .line 222
    :try_start_0
    invoke-virtual {p0}, Lcn/hgz/gongshi/MainActivity;->getAssets()Landroid/content/res/AssetManager;

    move-result-object v1

    invoke-virtual {v1, v0}, Landroid/content/res/AssetManager;->open(Ljava/lang/String;)Ljava/io/InputStream;

    move-result-object v1

    .line 223
    new-instance v4, Ljava/io/ByteArrayOutputStream;

    invoke-direct {v4}, Ljava/io/ByteArrayOutputStream;-><init>()V

    .line 224
    const/16 v5, 0x4000

    new-array v5, v5, [B

    .line 226
    :goto_2
    invoke-virtual {v1, v5}, Ljava/io/InputStream;->read([B)I

    move-result v6

    if-lez v6, :cond_6

    invoke-virtual {v4, v5, v2, v6}, Ljava/io/ByteArrayOutputStream;->write([BII)V

    goto :goto_2

    .line 227
    :cond_6
    invoke-virtual {v1}, Ljava/io/InputStream;->close()V

    .line 228
    invoke-virtual {v4}, Ljava/io/ByteArrayOutputStream;->toByteArray()[B

    move-result-object v1
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 232
    goto :goto_3

    .line 229
    :catch_0
    move-exception v1

    .line 230
    nop

    .line 231
    const-string v1, "not found"

    sget-object v3, Ljava/nio/charset/StandardCharsets;->UTF_8:Ljava/nio/charset/Charset;

    invoke-virtual {v1, v3}, Ljava/lang/String;->getBytes(Ljava/nio/charset/Charset;)[B

    move-result-object v1

    const/4 v3, 0x0

    .line 233
    :goto_3
    new-instance v2, Ljava/lang/StringBuilder;

    invoke-direct {v2}, Ljava/lang/StringBuilder;-><init>()V

    const-string v4, "HTTP/1.1 "

    invoke-virtual {v2, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    if-eqz v3, :cond_7

    const-string v3, "200 OK"

    goto :goto_4

    :cond_7
    const-string v3, "404 Not Found"

    :goto_4
    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    const-string v3, "\r\nContent-Type: "

    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    .line 234
    invoke-static {v0}, Lcn/hgz/gongshi/MainActivity;->mime(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v0

    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    const-string v2, "\r\nContent-Length: "

    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    array-length v2, v1

    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    move-result-object v0

    const-string v2, "\r\nCache-Control: no-store\r\nConnection: close\r\n\r\n"

    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    .line 238
    invoke-virtual {p1}, Ljava/net/Socket;->getOutputStream()Ljava/io/OutputStream;

    move-result-object p1

    .line 239
    sget-object v2, Ljava/nio/charset/StandardCharsets;->UTF_8:Ljava/nio/charset/Charset;

    invoke-virtual {v0, v2}, Ljava/lang/String;->getBytes(Ljava/nio/charset/Charset;)[B

    move-result-object v0

    invoke-virtual {p1, v0}, Ljava/io/OutputStream;->write([B)V

    .line 240
    invoke-virtual {p1, v1}, Ljava/io/OutputStream;->write([B)V

    .line 241
    invoke-virtual {p1}, Ljava/io/OutputStream;->flush()V

    .line 242
    return-void
.end method

.method startServer()I
    .locals 7
    .annotation system Ldalvik/annotation/Throws;
        value = {
            Ljava/io/IOException;
        }
    .end annotation

    .line 180
    const-string v0, "127.0.0.1"

    invoke-static {v0}, Ljava/net/InetAddress;->getByName(Ljava/lang/String;)Ljava/net/InetAddress;

    move-result-object v0

    .line 181
    nop

    .line 182
    const/4 v1, 0x0

    const/4 v2, 0x0

    :goto_0
    const/16 v3, 0x14

    if-ge v2, v3, :cond_1

    .line 184
    :try_start_0
    new-instance v1, Ljava/net/ServerSocket;

    invoke-direct {v1}, Ljava/net/ServerSocket;-><init>()V

    .line 185
    const/4 v3, 0x1

    invoke-virtual {v1, v3}, Ljava/net/ServerSocket;->setReuseAddress(Z)V

    .line 186
    new-instance v4, Ljava/net/InetSocketAddress;

    const/16 v5, 0x2242

    invoke-direct {v4, v0, v5}, Ljava/net/InetSocketAddress;-><init>(Ljava/net/InetAddress;I)V

    const/16 v6, 0x8

    invoke-virtual {v1, v4, v6}, Ljava/net/ServerSocket;->bind(Ljava/net/SocketAddress;I)V

    .line 187
    iput-object v1, p0, Lcn/hgz/gongshi/MainActivity;->server:Ljava/net/ServerSocket;

    .line 188
    new-instance v1, Ljava/lang/Thread;

    new-instance v4, Lcn/hgz/gongshi/MainActivity$ServerRunner;

    invoke-direct {v4, p0}, Lcn/hgz/gongshi/MainActivity$ServerRunner;-><init>(Lcn/hgz/gongshi/MainActivity;)V

    const-string v6, "assets-http"

    invoke-direct {v1, v4, v6}, Ljava/lang/Thread;-><init>(Ljava/lang/Runnable;Ljava/lang/String;)V

    .line 189
    invoke-virtual {v1, v3}, Ljava/lang/Thread;->setDaemon(Z)V

    .line 190
    invoke-virtual {v1}, Ljava/lang/Thread;->start()V
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 191
    return v5

    .line 192
    :catch_0
    move-exception v1

    .line 193
    nop

    .line 194
    const/4 v3, 0x6

    if-ge v2, v3, :cond_0

    const-wide/16 v3, 0x78

    goto :goto_1

    :cond_0
    const-wide/16 v3, 0x12c

    :goto_1
    :try_start_1
    invoke-static {v3, v4}, Ljava/lang/Thread;->sleep(J)V
    :try_end_1
    .catch Ljava/lang/InterruptedException; {:try_start_1 .. :try_end_1} :catch_1

    goto :goto_2

    :catch_1
    move-exception v3

    .line 182
    :goto_2
    add-int/lit8 v2, v2, 0x1

    goto :goto_0

    .line 197
    :cond_1
    const-string v0, "gongshi"

    const-string v2, "fixed port unavailable"

    invoke-static {v0, v2, v1}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 198
    if-nez v1, :cond_2

    new-instance v1, Ljava/io/IOException;

    const-string v0, "bind failed"

    invoke-direct {v1, v0}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    :cond_2
    throw v1
.end method
