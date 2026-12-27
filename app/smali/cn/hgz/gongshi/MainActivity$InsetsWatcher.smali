.class Lcn/hgz/gongshi/MainActivity$InsetsWatcher;
.super Ljava/lang/Object;
.source "MainActivity.java"

# interfaces
.implements Landroid/view/View$OnApplyWindowInsetsListener;


# annotations
.annotation system Ldalvik/annotation/EnclosingClass;
    value = Lcn/hgz/gongshi/MainActivity;
.end annotation

.annotation system Ldalvik/annotation/InnerClass;
    accessFlags = 0x8
    name = "InsetsWatcher"
.end annotation


# instance fields
.field private final act:Lcn/hgz/gongshi/MainActivity;


# direct methods
.method constructor <init>(Lcn/hgz/gongshi/MainActivity;)V
    .locals 0

    .line 405
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lcn/hgz/gongshi/MainActivity$InsetsWatcher;->act:Lcn/hgz/gongshi/MainActivity;

    return-void
.end method


# virtual methods
.method public onApplyWindowInsets(Landroid/view/View;Landroid/view/WindowInsets;)Landroid/view/WindowInsets;
    .locals 4

    .line 407
    nop

    .line 408
    sget p1, Landroid/os/Build$VERSION;->SDK_INT:I

    const/16 v0, 0x1e

    const/4 v1, 0x0

    if-lt p1, v0, :cond_0

    .line 409
    invoke-static {}, Landroid/view/WindowInsets$Type;->systemBars()I

    move-result p1

    invoke-virtual {p2, p1}, Landroid/view/WindowInsets;->getInsets(I)Landroid/graphics/Insets;

    move-result-object p1

    .line 410
    invoke-static {}, Landroid/view/WindowInsets$Type;->ime()I

    move-result v0

    invoke-virtual {p2, v0}, Landroid/view/WindowInsets;->getInsets(I)Landroid/graphics/Insets;

    move-result-object v0

    .line 411
    iget v2, p1, Landroid/graphics/Insets;->top:I

    iget p1, p1, Landroid/graphics/Insets;->bottom:I

    .line 412
    iget v0, v0, Landroid/graphics/Insets;->bottom:I

    sub-int/2addr v0, p1

    invoke-static {v1, v0}, Ljava/lang/Math;->max(II)I

    move-result v0

    .line 413
    goto :goto_0

    .line 414
    :cond_0
    invoke-virtual {p2}, Landroid/view/WindowInsets;->getStableInsetTop()I

    move-result v2

    .line 415
    invoke-virtual {p2}, Landroid/view/WindowInsets;->getStableInsetBottom()I

    move-result p1

    .line 416
    invoke-virtual {p2}, Landroid/view/WindowInsets;->getSystemWindowInsetBottom()I

    move-result v0

    sub-int/2addr v0, p1

    invoke-static {v1, v0}, Ljava/lang/Math;->max(II)I

    move-result v0

    .line 418
    :goto_0
    iget-object v1, p0, Lcn/hgz/gongshi/MainActivity$InsetsWatcher;->act:Lcn/hgz/gongshi/MainActivity;

    invoke-virtual {v1}, Lcn/hgz/gongshi/MainActivity;->getResources()Landroid/content/res/Resources;

    move-result-object v1

    invoke-virtual {v1}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    move-result-object v1

    iget v1, v1, Landroid/util/DisplayMetrics;->density:F

    .line 419
    iget-object v3, p0, Lcn/hgz/gongshi/MainActivity$InsetsWatcher;->act:Lcn/hgz/gongshi/MainActivity;

    int-to-float v2, v2

    div-float/2addr v2, v1

    iput v2, v3, Lcn/hgz/gongshi/MainActivity;->insetTop:F

    iget-object v2, p0, Lcn/hgz/gongshi/MainActivity$InsetsWatcher;->act:Lcn/hgz/gongshi/MainActivity;

    int-to-float p1, p1

    div-float/2addr p1, v1

    iput p1, v2, Lcn/hgz/gongshi/MainActivity;->insetBottom:F

    iget-object p1, p0, Lcn/hgz/gongshi/MainActivity$InsetsWatcher;->act:Lcn/hgz/gongshi/MainActivity;

    int-to-float v0, v0

    div-float/2addr v0, v1

    iput v0, p1, Lcn/hgz/gongshi/MainActivity;->insetIme:F

    .line 420
    iget-object p1, p0, Lcn/hgz/gongshi/MainActivity$InsetsWatcher;->act:Lcn/hgz/gongshi/MainActivity;

    invoke-virtual {p1}, Lcn/hgz/gongshi/MainActivity;->pushInsets()V

    .line 421
    return-object p2
.end method
