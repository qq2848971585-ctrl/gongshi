.class Lcn/hgz/gongshi/MainActivity$ServerRunner;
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
    name = "ServerRunner"
.end annotation


# instance fields
.field private final act:Lcn/hgz/gongshi/MainActivity;


# direct methods
.method constructor <init>(Lcn/hgz/gongshi/MainActivity;)V
    .locals 0

    .line 433
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lcn/hgz/gongshi/MainActivity$ServerRunner;->act:Lcn/hgz/gongshi/MainActivity;

    return-void
.end method


# virtual methods
.method public run()V
    .locals 2

    .line 435
    nop

    :goto_0
    iget-object v0, p0, Lcn/hgz/gongshi/MainActivity$ServerRunner;->act:Lcn/hgz/gongshi/MainActivity;

    iget-boolean v0, v0, Lcn/hgz/gongshi/MainActivity;->running:Z

    if-eqz v0, :cond_3

    .line 436
    nop

    .line 438
    const/4 v0, 0x0

    :try_start_0
    iget-object v1, p0, Lcn/hgz/gongshi/MainActivity$ServerRunner;->act:Lcn/hgz/gongshi/MainActivity;

    iget-object v1, v1, Lcn/hgz/gongshi/MainActivity;->server:Ljava/net/ServerSocket;

    invoke-virtual {v1}, Ljava/net/ServerSocket;->accept()Ljava/net/Socket;

    move-result-object v0

    .line 439
    iget-object v1, p0, Lcn/hgz/gongshi/MainActivity$ServerRunner;->act:Lcn/hgz/gongshi/MainActivity;

    invoke-virtual {v1, v0}, Lcn/hgz/gongshi/MainActivity;->serve(Ljava/net/Socket;)V
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_1
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 443
    if-eqz v0, :cond_1

    :try_start_1
    invoke-virtual {v0}, Ljava/net/Socket;->close()V
    :try_end_1
    .catch Ljava/io/IOException; {:try_start_1 .. :try_end_1} :catch_0

    goto :goto_1

    :catch_0
    move-exception v0

    goto :goto_1

    :catchall_0
    move-exception v1

    goto :goto_2

    .line 440
    :catch_1
    move-exception v1

    .line 441
    :try_start_2
    iget-object v1, p0, Lcn/hgz/gongshi/MainActivity$ServerRunner;->act:Lcn/hgz/gongshi/MainActivity;

    iget-boolean v1, v1, Lcn/hgz/gongshi/MainActivity;->running:Z
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    if-nez v1, :cond_0

    .line 443
    if-eqz v0, :cond_3

    :try_start_3
    invoke-virtual {v0}, Ljava/net/Socket;->close()V
    :try_end_3
    .catch Ljava/io/IOException; {:try_start_3 .. :try_end_3} :catch_2

    goto :goto_4

    :catch_2
    move-exception v0

    goto :goto_4

    :cond_0
    if-eqz v0, :cond_1

    :try_start_4
    invoke-virtual {v0}, Ljava/net/Socket;->close()V
    :try_end_4
    .catch Ljava/io/IOException; {:try_start_4 .. :try_end_4} :catch_0

    .line 445
    :cond_1
    :goto_1
    goto :goto_0

    .line 443
    :goto_2
    if-eqz v0, :cond_2

    :try_start_5
    invoke-virtual {v0}, Ljava/net/Socket;->close()V
    :try_end_5
    .catch Ljava/io/IOException; {:try_start_5 .. :try_end_5} :catch_3

    goto :goto_3

    :catch_3
    move-exception v0

    .line 444
    :cond_2
    :goto_3
    throw v1

    .line 446
    :cond_3
    :goto_4
    return-void
.end method
