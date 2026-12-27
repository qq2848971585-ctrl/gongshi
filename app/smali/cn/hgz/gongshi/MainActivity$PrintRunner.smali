.class Lcn/hgz/gongshi/MainActivity$PrintRunner;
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
    name = "PrintRunner"
.end annotation


# instance fields
.field private final act:Lcn/hgz/gongshi/MainActivity;


# direct methods
.method constructor <init>(Lcn/hgz/gongshi/MainActivity;)V
    .locals 0

    .line 587
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lcn/hgz/gongshi/MainActivity$PrintRunner;->act:Lcn/hgz/gongshi/MainActivity;

    return-void
.end method


# virtual methods
.method public run()V
    .locals 4

    .line 589
    iget-object v0, p0, Lcn/hgz/gongshi/MainActivity$PrintRunner;->act:Lcn/hgz/gongshi/MainActivity;

    const-string v1, "print"

    invoke-virtual {v0, v1}, Lcn/hgz/gongshi/MainActivity;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Landroid/print/PrintManager;

    .line 590
    if-nez v0, :cond_0

    iget-object v0, p0, Lcn/hgz/gongshi/MainActivity$PrintRunner;->act:Lcn/hgz/gongshi/MainActivity;

    const-string v1, "\u6b64\u8bbe\u5907\u4e0d\u652f\u6301\u6253\u5370"

    const/4 v2, 0x0

    invoke-static {v0, v1, v2}, Landroid/widget/Toast;->makeText(Landroid/content/Context;Ljava/lang/CharSequence;I)Landroid/widget/Toast;

    move-result-object v0

    invoke-virtual {v0}, Landroid/widget/Toast;->show()V

    return-void

    .line 591
    :cond_0
    iget-object v1, p0, Lcn/hgz/gongshi/MainActivity$PrintRunner;->act:Lcn/hgz/gongshi/MainActivity;

    iget-object v1, v1, Lcn/hgz/gongshi/MainActivity;->web:Landroid/webkit/WebView;

    const-string v2, "\u5de5\u65f6\u8bb0\u5f55"

    invoke-virtual {v1, v2}, Landroid/webkit/WebView;->createPrintDocumentAdapter(Ljava/lang/String;)Landroid/print/PrintDocumentAdapter;

    move-result-object v1

    const/4 v3, 0x0

    invoke-virtual {v0, v2, v1, v3}, Landroid/print/PrintManager;->print(Ljava/lang/String;Landroid/print/PrintDocumentAdapter;Landroid/print/PrintAttributes;)Landroid/print/PrintJob;

    .line 592
    return-void
.end method
