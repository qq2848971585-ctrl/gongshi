.class Lcn/hgz/gongshi/MainActivity$Chrome;
.super Landroid/webkit/WebChromeClient;
.source "MainActivity.java"


# annotations
.annotation system Ldalvik/annotation/EnclosingClass;
    value = Lcn/hgz/gongshi/MainActivity;
.end annotation

.annotation system Ldalvik/annotation/InnerClass;
    accessFlags = 0x8
    name = "Chrome"
.end annotation


# instance fields
.field private final act:Lcn/hgz/gongshi/MainActivity;


# direct methods
.method constructor <init>(Lcn/hgz/gongshi/MainActivity;)V
    .locals 0

    .line 601
    invoke-direct {p0}, Landroid/webkit/WebChromeClient;-><init>()V

    iput-object p1, p0, Lcn/hgz/gongshi/MainActivity$Chrome;->act:Lcn/hgz/gongshi/MainActivity;

    return-void
.end method


# virtual methods
.method public onShowFileChooser(Landroid/webkit/WebView;Landroid/webkit/ValueCallback;Landroid/webkit/WebChromeClient$FileChooserParams;)Z
    .locals 0
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "(",
            "Landroid/webkit/WebView;",
            "Landroid/webkit/ValueCallback<",
            "[",
            "Landroid/net/Uri;",
            ">;",
            "Landroid/webkit/WebChromeClient$FileChooserParams;",
            ")Z"
        }
    .end annotation

    .line 606
    iget-object p1, p0, Lcn/hgz/gongshi/MainActivity$Chrome;->act:Lcn/hgz/gongshi/MainActivity;

    invoke-virtual {p1, p2, p3}, Lcn/hgz/gongshi/MainActivity;->openFilePicker(Landroid/webkit/ValueCallback;Landroid/webkit/WebChromeClient$FileChooserParams;)Z

    move-result p1

    return p1
.end method
