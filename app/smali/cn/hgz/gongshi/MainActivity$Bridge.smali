.class Lcn/hgz/gongshi/MainActivity$Bridge;
.super Ljava/lang/Object;
.source "MainActivity.java"


# annotations
.annotation system Ldalvik/annotation/EnclosingClass;
    value = Lcn/hgz/gongshi/MainActivity;
.end annotation

.annotation system Ldalvik/annotation/InnerClass;
    accessFlags = 0x8
    name = "Bridge"
.end annotation


# instance fields
.field private final act:Lcn/hgz/gongshi/MainActivity;


# direct methods
.method constructor <init>(Lcn/hgz/gongshi/MainActivity;)V
    .locals 0

    .line 452
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lcn/hgz/gongshi/MainActivity$Bridge;->act:Lcn/hgz/gongshi/MainActivity;

    return-void
.end method


# virtual methods
.method public askNotify()V
    .locals 2
    .annotation runtime Landroid/webkit/JavascriptInterface;
    .end annotation

    .line 547
    iget-object v0, p0, Lcn/hgz/gongshi/MainActivity$Bridge;->act:Lcn/hgz/gongshi/MainActivity;

    new-instance v1, Lcn/hgz/gongshi/MainActivity$NotifyPermRunner;

    invoke-direct {v1, v0}, Lcn/hgz/gongshi/MainActivity$NotifyPermRunner;-><init>(Lcn/hgz/gongshi/MainActivity;)V

    invoke-virtual {v0, v1}, Lcn/hgz/gongshi/MainActivity;->runOnUiThread(Ljava/lang/Runnable;)V

    .line 548
    return-void
.end method

.method public exportTemplate(Ljava/lang/String;)V
    .locals 5
    .annotation runtime Landroid/webkit/JavascriptInterface;
    .end annotation

    .line 513
    :try_start_0
    iget-object v0, p0, Lcn/hgz/gongshi/MainActivity$Bridge;->act:Lcn/hgz/gongshi/MainActivity;

    invoke-virtual {v0}, Lcn/hgz/gongshi/MainActivity;->getAssets()Landroid/content/res/AssetManager;

    move-result-object v0

    const-string v1, "template.xlsx"

    invoke-virtual {v0, v1}, Landroid/content/res/AssetManager;->open(Ljava/lang/String;)Ljava/io/InputStream;

    move-result-object v0

    .line 514
    new-instance v1, Ljava/io/ByteArrayOutputStream;

    invoke-direct {v1}, Ljava/io/ByteArrayOutputStream;-><init>()V

    .line 515
    const/16 v2, 0x4000

    new-array v2, v2, [B

    .line 517
    :goto_0
    invoke-virtual {v0, v2}, Ljava/io/InputStream;->read([B)I

    move-result v3

    if-lez v3, :cond_0

    const/4 v4, 0x0

    invoke-virtual {v1, v2, v4, v3}, Ljava/io/ByteArrayOutputStream;->write([BII)V

    goto :goto_0

    .line 518
    :cond_0
    invoke-virtual {v0}, Ljava/io/InputStream;->close()V

    .line 520
    const/4 v0, 0x0

    invoke-static {v0}, Lcn/hgz/gongshi/widget/MiniJson;->obj(Ljava/lang/Object;)Ljava/util/Map;

    .line 521
    nop

    .line 522
    invoke-static {p1}, Lcn/hgz/gongshi/widget/MiniJson;->parse(Ljava/lang/String;)Ljava/lang/Object;

    move-result-object p1

    invoke-static {p1}, Lcn/hgz/gongshi/widget/MiniJson;->obj(Ljava/lang/Object;)Ljava/util/Map;

    move-result-object p1

    .line 523
    invoke-virtual {v1}, Ljava/io/ByteArrayOutputStream;->toByteArray()[B

    move-result-object v0

    invoke-static {v0, p1}, Lcn/hgz/gongshi/widget/TemplateXlsx;->buildFrom([BLjava/util/Map;)[B

    move-result-object v0

    .line 524
    const-string v1, "year"

    const-wide v2, 0x409fa80000000000L    # 2026.0

    invoke-static {p1, v1, v2, v3}, Lcn/hgz/gongshi/widget/MiniJson;->num(Ljava/util/Map;Ljava/lang/String;D)D

    move-result-wide v1

    double-to-int p1, v1

    .line 525
    iget-object v1, p0, Lcn/hgz/gongshi/MainActivity$Bridge;->act:Lcn/hgz/gongshi/MainActivity;

    new-instance v2, Ljava/lang/StringBuilder;

    invoke-direct {v2}, Ljava/lang/StringBuilder;-><init>()V

    const-string v3, "\u5de5\u65f6\u8bb0\u5f55_"

    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    invoke-virtual {v2, p1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    move-result-object p1

    const-string v2, ".xlsx"

    invoke-virtual {p1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    const-string v2, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"

    invoke-virtual {v1, p1, v2, v0}, Lcn/hgz/gongshi/MainActivity;->saveBytes(Ljava/lang/String;Ljava/lang/String;[B)V

    .line 527
    iget-object p1, p0, Lcn/hgz/gongshi/MainActivity$Bridge;->act:Lcn/hgz/gongshi/MainActivity;

    new-instance v1, Lcn/hgz/gongshi/MainActivity$ToastRunner;

    new-instance v2, Ljava/lang/StringBuilder;

    invoke-direct {v2}, Ljava/lang/StringBuilder;-><init>()V

    const-string v3, "\u5df2\u6309\u539f\u8868\u683c\u6a21\u677f\u5bfc\u51fa\uff1a"

    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    array-length v0, v0

    div-int/lit16 v0, v0, 0x400

    int-to-float v0, v0

    invoke-static {v0}, Ljava/lang/Math;->round(F)I

    move-result v0

    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    move-result-object v0

    const-string v2, " KB"

    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    invoke-direct {v1, p1, v0}, Lcn/hgz/gongshi/MainActivity$ToastRunner;-><init>(Lcn/hgz/gongshi/MainActivity;Ljava/lang/String;)V

    invoke-virtual {p1, v1}, Lcn/hgz/gongshi/MainActivity;->runOnUiThread(Ljava/lang/Runnable;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 531
    goto :goto_2

    .line 528
    :catch_0
    move-exception p1

    .line 529
    invoke-virtual {p1}, Ljava/lang/Exception;->getMessage()Ljava/lang/String;

    move-result-object v0

    if-nez v0, :cond_1

    invoke-virtual {p1}, Ljava/lang/Exception;->toString()Ljava/lang/String;

    move-result-object p1

    goto :goto_1

    :cond_1
    invoke-virtual {p1}, Ljava/lang/Exception;->getMessage()Ljava/lang/String;

    move-result-object p1

    .line 530
    :goto_1
    iget-object v0, p0, Lcn/hgz/gongshi/MainActivity$Bridge;->act:Lcn/hgz/gongshi/MainActivity;

    new-instance v1, Lcn/hgz/gongshi/MainActivity$ToastRunner;

    new-instance v2, Ljava/lang/StringBuilder;

    invoke-direct {v2}, Ljava/lang/StringBuilder;-><init>()V

    const-string v3, "\u6a21\u677f\u5bfc\u51fa\u5931\u8d25\uff1a"

    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    invoke-virtual {v2, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    invoke-direct {v1, v0, p1}, Lcn/hgz/gongshi/MainActivity$ToastRunner;-><init>(Lcn/hgz/gongshi/MainActivity;Ljava/lang/String;)V

    invoke-virtual {v0, v1}, Lcn/hgz/gongshi/MainActivity;->runOnUiThread(Ljava/lang/Runnable;)V

    .line 532
    :goto_2
    return-void
.end method

.method public isSystemDark()Z
    .locals 3
    .annotation runtime Landroid/webkit/JavascriptInterface;
    .end annotation

    .line 537
    const/4 v0, 0x0

    :try_start_0
    iget-object v1, p0, Lcn/hgz/gongshi/MainActivity$Bridge;->act:Lcn/hgz/gongshi/MainActivity;

    invoke-virtual {v1}, Lcn/hgz/gongshi/MainActivity;->getResources()Landroid/content/res/Resources;

    move-result-object v1

    invoke-virtual {v1}, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;

    move-result-object v1

    iget v1, v1, Landroid/content/res/Configuration;->uiMode:I
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    and-int/lit8 v1, v1, 0x30

    const/16 v2, 0x20

    if-ne v1, v2, :cond_0

    const/4 v0, 0x1

    :cond_0
    return v0

    .line 540
    :catch_0
    move-exception v1

    .line 541
    return v0
.end method

.method public openNotifySettings()V
    .locals 2
    .annotation runtime Landroid/webkit/JavascriptInterface;
    .end annotation

    iget-object v0, p0, Lcn/hgz/gongshi/MainActivity$Bridge;->act:Lcn/hgz/gongshi/MainActivity;

    new-instance v1, Lcn/hgz/gongshi/MainActivity$NotifySettingsRunner;

    invoke-direct {v1, v0}, Lcn/hgz/gongshi/MainActivity$NotifySettingsRunner;-><init>(Lcn/hgz/gongshi/MainActivity;)V

    invoke-virtual {v0, v1}, Lcn/hgz/gongshi/MainActivity;->runOnUiThread(Ljava/lang/Runnable;)V

    return-void
.end method

.method public openUrl(Ljava/lang/String;)V
    .locals 2
    .annotation runtime Landroid/webkit/JavascriptInterface;
    .end annotation

    iget-object v0, p0, Lcn/hgz/gongshi/MainActivity$Bridge;->act:Lcn/hgz/gongshi/MainActivity;

    new-instance v1, Lcn/hgz/gongshi/MainActivity$UrlRunner;

    invoke-direct {v1, v0, p1}, Lcn/hgz/gongshi/MainActivity$UrlRunner;-><init>(Lcn/hgz/gongshi/MainActivity;Ljava/lang/String;)V

    invoke-virtual {v0, v1}, Lcn/hgz/gongshi/MainActivity;->runOnUiThread(Ljava/lang/Runnable;)V

    return-void
.end method

.method public exitApp()V
    .locals 2
    .annotation runtime Landroid/webkit/JavascriptInterface;
    .end annotation

    iget-object v0, p0, Lcn/hgz/gongshi/MainActivity$Bridge;->act:Lcn/hgz/gongshi/MainActivity;

    new-instance v1, Lcn/hgz/gongshi/MainActivity$ExitRunner;

    invoke-direct {v1, v0}, Lcn/hgz/gongshi/MainActivity$ExitRunner;-><init>(Lcn/hgz/gongshi/MainActivity;)V

    invoke-virtual {v0, v1}, Lcn/hgz/gongshi/MainActivity;->runOnUiThread(Ljava/lang/Runnable;)V

    return-void
.end method

.method public openAppSettings()V
    .locals 2
    .annotation runtime Landroid/webkit/JavascriptInterface;
    .end annotation

    iget-object v0, p0, Lcn/hgz/gongshi/MainActivity$Bridge;->act:Lcn/hgz/gongshi/MainActivity;

    new-instance v1, Lcn/hgz/gongshi/MainActivity$AppSettingsRunner;

    invoke-direct {v1, v0}, Lcn/hgz/gongshi/MainActivity$AppSettingsRunner;-><init>(Lcn/hgz/gongshi/MainActivity;)V

    invoke-virtual {v0, v1}, Lcn/hgz/gongshi/MainActivity;->runOnUiThread(Ljava/lang/Runnable;)V

    return-void
.end method

.method public pinWidget()V
    .locals 2
    .annotation runtime Landroid/webkit/JavascriptInterface;
    .end annotation

    .line 576
    iget-object v0, p0, Lcn/hgz/gongshi/MainActivity$Bridge;->act:Lcn/hgz/gongshi/MainActivity;

    new-instance v1, Lcn/hgz/gongshi/MainActivity$PinRunner;

    invoke-direct {v1, v0}, Lcn/hgz/gongshi/MainActivity$PinRunner;-><init>(Lcn/hgz/gongshi/MainActivity;)V

    invoke-virtual {v0, v1}, Lcn/hgz/gongshi/MainActivity;->runOnUiThread(Ljava/lang/Runnable;)V

    .line 577
    return-void
.end method

.method public platform()Ljava/lang/String;
    .locals 1
    .annotation runtime Landroid/webkit/JavascriptInterface;
    .end annotation

    .line 455
    const-string v0, "android"

    return-object v0
.end method

.method public printPage()V
    .locals 2
    .annotation runtime Landroid/webkit/JavascriptInterface;
    .end annotation

    .line 506
    iget-object v0, p0, Lcn/hgz/gongshi/MainActivity$Bridge;->act:Lcn/hgz/gongshi/MainActivity;

    new-instance v1, Lcn/hgz/gongshi/MainActivity$PrintRunner;

    invoke-direct {v1, v0}, Lcn/hgz/gongshi/MainActivity$PrintRunner;-><init>(Lcn/hgz/gongshi/MainActivity;)V

    invoke-virtual {v0, v1}, Lcn/hgz/gongshi/MainActivity;->runOnUiThread(Ljava/lang/Runnable;)V

    .line 507
    return-void
.end method

.method private requestStoragePermission()V
    .locals 2

    iget-object v0, p0, Lcn/hgz/gongshi/MainActivity$Bridge;->act:Lcn/hgz/gongshi/MainActivity;

    new-instance v1, Lcn/hgz/gongshi/MainActivity$StoragePermRunner;

    invoke-direct {v1, v0}, Lcn/hgz/gongshi/MainActivity$StoragePermRunner;-><init>(Lcn/hgz/gongshi/MainActivity;)V

    invoke-virtual {v0, v1}, Lcn/hgz/gongshi/MainActivity;->runOnUiThread(Ljava/lang/Runnable;)V

    return-void
.end method

.method private storageReady()Z
    .locals 3

    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    const/16 v1, 0x17

    if-ge v0, v1, :cond_0

    const/4 v0, 0x1

    return v0

    :cond_0
    const/16 v1, 0x1d

    if-lt v0, v1, :cond_1

    const/4 v0, 0x1

    return v0

    :cond_1
    iget-object v0, p0, Lcn/hgz/gongshi/MainActivity$Bridge;->act:Lcn/hgz/gongshi/MainActivity;

    const-string v1, "android.permission.WRITE_EXTERNAL_STORAGE"

    invoke-virtual {v0, v1}, Lcn/hgz/gongshi/MainActivity;->checkSelfPermission(Ljava/lang/String;)I

    move-result v0

    if-nez v0, :cond_2

    const/4 v0, 0x1

    return v0

    :cond_2
    const/4 v0, 0x0

    return v0
.end method

.method public saveFile(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V
    .locals 2
    .annotation runtime Landroid/webkit/JavascriptInterface;
    .end annotation

    .line 460
    invoke-direct {p0}, Lcn/hgz/gongshi/MainActivity$Bridge;->storageReady()Z

    move-result v0

    if-nez v0, :cond_storage_ok

    invoke-direct {p0}, Lcn/hgz/gongshi/MainActivity$Bridge;->requestStoragePermission()V

    return-void

    :cond_storage_ok
    :try_start_0
    iget-object v0, p0, Lcn/hgz/gongshi/MainActivity$Bridge;->act:Lcn/hgz/gongshi/MainActivity;

    invoke-virtual {v0, p1, p2, p3}, Lcn/hgz/gongshi/MainActivity;->saveText(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 461
    iget-object p2, p0, Lcn/hgz/gongshi/MainActivity$Bridge;->act:Lcn/hgz/gongshi/MainActivity;

    new-instance p3, Lcn/hgz/gongshi/MainActivity$ToastRunner;

    new-instance v0, Ljava/lang/StringBuilder;

    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    const-string v1, "\u5df2\u4fdd\u5b58\u5230\u300c\u4e0b\u8f7d\u300d\uff1a"

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    invoke-direct {p3, p2, p1}, Lcn/hgz/gongshi/MainActivity$ToastRunner;-><init>(Lcn/hgz/gongshi/MainActivity;Ljava/lang/String;)V

    invoke-virtual {p2, p3}, Lcn/hgz/gongshi/MainActivity;->runOnUiThread(Ljava/lang/Runnable;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 464
    goto :goto_0

    .line 462
    :catch_0
    move-exception p1

    .line 463
    iget-object p2, p0, Lcn/hgz/gongshi/MainActivity$Bridge;->act:Lcn/hgz/gongshi/MainActivity;

    new-instance p3, Lcn/hgz/gongshi/MainActivity$ToastRunner;

    new-instance v0, Ljava/lang/StringBuilder;

    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    const-string v1, "\u4fdd\u5b58\u5931\u8d25\uff1a"

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {p1}, Ljava/lang/Exception;->getMessage()Ljava/lang/String;

    move-result-object p1

    invoke-virtual {v0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    invoke-direct {p3, p2, p1}, Lcn/hgz/gongshi/MainActivity$ToastRunner;-><init>(Lcn/hgz/gongshi/MainActivity;Ljava/lang/String;)V

    invoke-virtual {p2, p3}, Lcn/hgz/gongshi/MainActivity;->runOnUiThread(Ljava/lang/Runnable;)V

    .line 465
    :goto_0
    return-void
.end method

.method public saveFileB64(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V
    .locals 2
    .annotation runtime Landroid/webkit/JavascriptInterface;
    .end annotation

    .line 470
    invoke-direct {p0}, Lcn/hgz/gongshi/MainActivity$Bridge;->storageReady()Z

    move-result v0

    if-nez v0, :cond_storage_ok

    invoke-direct {p0}, Lcn/hgz/gongshi/MainActivity$Bridge;->requestStoragePermission()V

    return-void

    :cond_storage_ok
    const/4 v0, 0x0

    :try_start_0
    invoke-static {p3, v0}, Landroid/util/Base64;->decode(Ljava/lang/String;I)[B

    move-result-object p3

    .line 471
    iget-object v0, p0, Lcn/hgz/gongshi/MainActivity$Bridge;->act:Lcn/hgz/gongshi/MainActivity;

    invoke-virtual {v0, p1, p2, p3}, Lcn/hgz/gongshi/MainActivity;->saveBytes(Ljava/lang/String;Ljava/lang/String;[B)V

    .line 472
    iget-object p2, p0, Lcn/hgz/gongshi/MainActivity$Bridge;->act:Lcn/hgz/gongshi/MainActivity;

    new-instance p3, Lcn/hgz/gongshi/MainActivity$ToastRunner;

    new-instance v0, Ljava/lang/StringBuilder;

    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    const-string v1, "\u5df2\u4fdd\u5b58\u5230\u300c\u4e0b\u8f7d\u300d\uff1a"

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    invoke-direct {p3, p2, p1}, Lcn/hgz/gongshi/MainActivity$ToastRunner;-><init>(Lcn/hgz/gongshi/MainActivity;Ljava/lang/String;)V

    invoke-virtual {p2, p3}, Lcn/hgz/gongshi/MainActivity;->runOnUiThread(Ljava/lang/Runnable;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 475
    goto :goto_0

    .line 473
    :catch_0
    move-exception p1

    .line 474
    iget-object p2, p0, Lcn/hgz/gongshi/MainActivity$Bridge;->act:Lcn/hgz/gongshi/MainActivity;

    new-instance p3, Lcn/hgz/gongshi/MainActivity$ToastRunner;

    new-instance v0, Ljava/lang/StringBuilder;

    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    const-string v1, "\u4fdd\u5b58\u5931\u8d25\uff1a"

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {p1}, Ljava/lang/Exception;->getMessage()Ljava/lang/String;

    move-result-object p1

    invoke-virtual {v0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    invoke-direct {p3, p2, p1}, Lcn/hgz/gongshi/MainActivity$ToastRunner;-><init>(Lcn/hgz/gongshi/MainActivity;Ljava/lang/String;)V

    invoke-virtual {p2, p3}, Lcn/hgz/gongshi/MainActivity;->runOnUiThread(Ljava/lang/Runnable;)V

    .line 476
    :goto_0
    return-void
.end method

.method public setDarkMode(Z)V
    .locals 2
    .annotation runtime Landroid/webkit/JavascriptInterface;
    .end annotation

    .line 581
    iget-object v0, p0, Lcn/hgz/gongshi/MainActivity$Bridge;->act:Lcn/hgz/gongshi/MainActivity;

    new-instance v1, Lcn/hgz/gongshi/MainActivity$BarIcons;

    invoke-direct {v1, v0, p1}, Lcn/hgz/gongshi/MainActivity$BarIcons;-><init>(Lcn/hgz/gongshi/MainActivity;Z)V

    invoke-virtual {v0, v1}, Lcn/hgz/gongshi/MainActivity;->runOnUiThread(Ljava/lang/Runnable;)V

    .line 582
    return-void
.end method

.method public splashDone(Ljava/lang/String;)V
    .locals 3
    .annotation runtime Landroid/webkit/JavascriptInterface;
    .end annotation

    .line 552
    iget-object v0, p0, Lcn/hgz/gongshi/MainActivity$Bridge;->act:Lcn/hgz/gongshi/MainActivity;

    new-instance v1, Lcn/hgz/gongshi/MainActivity$BgRunner;

    const-string v2, "dark"

    invoke-virtual {v2, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result p1

    invoke-direct {v1, v0, p1}, Lcn/hgz/gongshi/MainActivity$BgRunner;-><init>(Lcn/hgz/gongshi/MainActivity;Z)V

    invoke-virtual {v0, v1}, Lcn/hgz/gongshi/MainActivity;->runOnUiThread(Ljava/lang/Runnable;)V

    .line 553
    return-void
.end method

.method public syncWidget(Ljava/lang/String;)V
    .locals 2
    .annotation runtime Landroid/webkit/JavascriptInterface;
    .end annotation

    .line 558
    :try_start_0
    iget-object v0, p0, Lcn/hgz/gongshi/MainActivity$Bridge;->act:Lcn/hgz/gongshi/MainActivity;

    invoke-static {v0, p1}, Lcn/hgz/gongshi/widget/WidgetStore;->putSnapshot(Landroid/content/Context;Ljava/lang/String;)V

    .line 559
    iget-object p1, p0, Lcn/hgz/gongshi/MainActivity$Bridge;->act:Lcn/hgz/gongshi/MainActivity;

    invoke-static {p1}, Lcn/hgz/gongshi/widget/WidgetProvider;->refreshAll(Landroid/content/Context;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 562
    goto :goto_0

    .line 560
    :catch_0
    move-exception p1

    .line 561
    const-string v0, "gongshi"

    const-string v1, "syncWidget failed"

    invoke-static {v0, v1, p1}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 563
    :goto_0
    return-void
.end method

.method public takeQuickAdds()Ljava/lang/String;
    .locals 1
    .annotation runtime Landroid/webkit/JavascriptInterface;
    .end annotation

    .line 568
    :try_start_0
    iget-object v0, p0, Lcn/hgz/gongshi/MainActivity$Bridge;->act:Lcn/hgz/gongshi/MainActivity;

    invoke-static {v0}, Lcn/hgz/gongshi/widget/WidgetStore;->takePending(Landroid/content/Context;)Ljava/lang/String;

    move-result-object v0
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    return-object v0

    .line 569
    :catch_0
    move-exception v0

    .line 570
    const-string v0, "[]"

    return-object v0
.end method
