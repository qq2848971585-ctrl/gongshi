.class Lcn/hgz/gongshi/MainActivity$ToastRunner;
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
    name = "ToastRunner"
.end annotation


# instance fields
.field private final act:Lcn/hgz/gongshi/MainActivity;

.field private final msg:Ljava/lang/String;


# direct methods
.method constructor <init>(Lcn/hgz/gongshi/MainActivity;Ljava/lang/String;)V
    .locals 0

    .line 722
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lcn/hgz/gongshi/MainActivity$ToastRunner;->act:Lcn/hgz/gongshi/MainActivity;

    iput-object p2, p0, Lcn/hgz/gongshi/MainActivity$ToastRunner;->msg:Ljava/lang/String;

    return-void
.end method


# virtual methods
.method public run()V
    .locals 3

    .line 724
    iget-object v0, p0, Lcn/hgz/gongshi/MainActivity$ToastRunner;->act:Lcn/hgz/gongshi/MainActivity;

    iget-object v1, p0, Lcn/hgz/gongshi/MainActivity$ToastRunner;->msg:Ljava/lang/String;

    const/4 v2, 0x0

    invoke-static {v0, v1, v2}, Landroid/widget/Toast;->makeText(Landroid/content/Context;Ljava/lang/CharSequence;I)Landroid/widget/Toast;

    move-result-object v0

    invoke-virtual {v0}, Landroid/widget/Toast;->show()V

    .line 725
    return-void
.end method
