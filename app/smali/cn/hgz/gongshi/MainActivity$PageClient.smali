.class Lcn/hgz/gongshi/MainActivity$PageClient;
.super Landroid/webkit/WebViewClient;
.source "MainActivity.java"


# annotations
.annotation system Ldalvik/annotation/EnclosingClass;
    value = Lcn/hgz/gongshi/MainActivity;
.end annotation

.annotation system Ldalvik/annotation/InnerClass;
    accessFlags = 0x8
    name = "PageClient"
.end annotation


# instance fields
.field private final act:Lcn/hgz/gongshi/MainActivity;


# direct methods
.method constructor <init>(Lcn/hgz/gongshi/MainActivity;)V
    .locals 0

    .line 427
    invoke-direct {p0}, Landroid/webkit/WebViewClient;-><init>()V

    iput-object p1, p0, Lcn/hgz/gongshi/MainActivity$PageClient;->act:Lcn/hgz/gongshi/MainActivity;

    return-void
.end method


# virtual methods
.method public onPageFinished(Landroid/webkit/WebView;Ljava/lang/String;)V
    .locals 0

    .line 428
    iget-object p1, p0, Lcn/hgz/gongshi/MainActivity$PageClient;->act:Lcn/hgz/gongshi/MainActivity;

    invoke-virtual {p1}, Lcn/hgz/gongshi/MainActivity;->pushInsets()V

    return-void
.end method
