.class Lcn/hgz/gongshi/MainActivity$BgRunner;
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
    name = "BgRunner"
.end annotation


# instance fields
.field private final act:Lcn/hgz/gongshi/MainActivity;

.field private final dark:Z


# direct methods
.method constructor <init>(Lcn/hgz/gongshi/MainActivity;Z)V
    .locals 0

    .line 668
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lcn/hgz/gongshi/MainActivity$BgRunner;->act:Lcn/hgz/gongshi/MainActivity;

    iput-boolean p2, p0, Lcn/hgz/gongshi/MainActivity$BgRunner;->dark:Z

    return-void
.end method


# virtual methods
.method public run()V
    .locals 3

    .line 671
    :try_start_0
    iget-boolean v0, p0, Lcn/hgz/gongshi/MainActivity$BgRunner;->dark:Z

    if-eqz v0, :cond_0

    const v0, -0xe9edf1

    goto :goto_0

    :cond_0
    const v0, -0x4080e

    .line 672
    :goto_0
    iget-object v1, p0, Lcn/hgz/gongshi/MainActivity$BgRunner;->act:Lcn/hgz/gongshi/MainActivity;

    invoke-virtual {v1}, Lcn/hgz/gongshi/MainActivity;->getWindow()Landroid/view/Window;

    move-result-object v1

    new-instance v2, Landroid/graphics/drawable/ColorDrawable;

    invoke-direct {v2, v0}, Landroid/graphics/drawable/ColorDrawable;-><init>(I)V

    invoke-virtual {v1, v2}, Landroid/view/Window;->setBackgroundDrawable(Landroid/graphics/drawable/Drawable;)V

    .line 673
    iget-object v1, p0, Lcn/hgz/gongshi/MainActivity$BgRunner;->act:Lcn/hgz/gongshi/MainActivity;

    iget-object v1, v1, Lcn/hgz/gongshi/MainActivity;->web:Landroid/webkit/WebView;

    .line 674
    if-eqz v1, :cond_1

    invoke-virtual {v1, v0}, Landroid/webkit/WebView;->setBackgroundColor(I)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    goto :goto_1

    .line 675
    :catch_0
    move-exception v0

    :cond_1
    :goto_1
    nop

    .line 676
    return-void
.end method
