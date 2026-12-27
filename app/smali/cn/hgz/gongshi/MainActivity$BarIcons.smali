.class Lcn/hgz/gongshi/MainActivity$BarIcons;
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
    name = "BarIcons"
.end annotation


# instance fields
.field private final act:Lcn/hgz/gongshi/MainActivity;

.field private final dark:Z


# direct methods
.method constructor <init>(Lcn/hgz/gongshi/MainActivity;Z)V
    .locals 0

    .line 705
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lcn/hgz/gongshi/MainActivity$BarIcons;->act:Lcn/hgz/gongshi/MainActivity;

    iput-boolean p2, p0, Lcn/hgz/gongshi/MainActivity$BarIcons;->dark:Z

    return-void
.end method


# virtual methods
.method public run()V
    .locals 4

    .line 707
    iget-object v0, p0, Lcn/hgz/gongshi/MainActivity$BarIcons;->act:Lcn/hgz/gongshi/MainActivity;

    invoke-virtual {v0}, Lcn/hgz/gongshi/MainActivity;->getWindow()Landroid/view/Window;

    move-result-object v0

    invoke-virtual {v0}, Landroid/view/Window;->getDecorView()Landroid/view/View;

    move-result-object v0

    .line 708
    invoke-virtual {v0}, Landroid/view/View;->getSystemUiVisibility()I

    move-result v1

    .line 709
    sget v2, Landroid/os/Build$VERSION;->SDK_INT:I

    const/16 v3, 0x17

    if-lt v2, v3, :cond_1

    .line 710
    iget-boolean v2, p0, Lcn/hgz/gongshi/MainActivity$BarIcons;->dark:Z

    if-eqz v2, :cond_0

    and-int/lit16 v1, v1, -0x2001

    goto :goto_0

    :cond_0
    or-int/lit16 v1, v1, 0x2000

    .line 712
    :cond_1
    :goto_0
    sget v2, Landroid/os/Build$VERSION;->SDK_INT:I

    const/16 v3, 0x1a

    if-lt v2, v3, :cond_3

    .line 713
    iget-boolean v2, p0, Lcn/hgz/gongshi/MainActivity$BarIcons;->dark:Z

    if-eqz v2, :cond_2

    and-int/lit8 v1, v1, -0x11

    goto :goto_1

    :cond_2
    or-int/lit8 v1, v1, 0x10

    .line 715
    :cond_3
    :goto_1
    invoke-virtual {v0, v1}, Landroid/view/View;->setSystemUiVisibility(I)V

    .line 716
    return-void
.end method
