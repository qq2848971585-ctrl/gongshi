.class final Lcn/hgz/gongshi/widget/TemplateXlsx$Sst;
.super Ljava/lang/Object;
.source "TemplateXlsx.java"


# annotations
.annotation system Ldalvik/annotation/EnclosingClass;
    value = Lcn/hgz/gongshi/widget/TemplateXlsx;
.end annotation

.annotation system Ldalvik/annotation/InnerClass;
    accessFlags = 0x18
    name = "Sst"
.end annotation


# instance fields
.field added:Ljava/lang/StringBuilder;

.field next:I

.field xml:Ljava/lang/String;


# direct methods
.method constructor <init>(Ljava/lang/String;)V
    .locals 1

    .line 34
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 32
    new-instance v0, Ljava/lang/StringBuilder;

    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    iput-object v0, p0, Lcn/hgz/gongshi/widget/TemplateXlsx$Sst;->added:Ljava/lang/StringBuilder;

    .line 35
    if-nez p1, :cond_0

    const-string p1, ""

    :cond_0
    iput-object p1, p0, Lcn/hgz/gongshi/widget/TemplateXlsx$Sst;->xml:Ljava/lang/String;

    .line 36
    invoke-static {p1}, Lcn/hgz/gongshi/widget/TemplateXlsx$Sst;->countSi(Ljava/lang/String;)I

    move-result p1

    iput p1, p0, Lcn/hgz/gongshi/widget/TemplateXlsx$Sst;->next:I

    .line 37
    return-void
.end method

.method private static countSi(Ljava/lang/String;)I
    .locals 3

    .line 39
    const/4 v0, 0x0

    const/4 v1, 0x0

    .line 40
    :goto_0
    const-string v2, "<si>"

    invoke-virtual {p0, v2, v0}, Ljava/lang/String;->indexOf(Ljava/lang/String;I)I

    move-result v0

    if-ltz v0, :cond_0

    add-int/lit8 v1, v1, 0x1

    add-int/lit8 v0, v0, 0x4

    goto :goto_0

    .line 41
    :cond_0
    return v1
.end method


# virtual methods
.method add(Ljava/lang/String;)I
    .locals 3

    .line 44
    iget v0, p0, Lcn/hgz/gongshi/widget/TemplateXlsx$Sst;->next:I

    add-int/lit8 v1, v0, 0x1

    iput v1, p0, Lcn/hgz/gongshi/widget/TemplateXlsx$Sst;->next:I

    .line 45
    iget-object v1, p0, Lcn/hgz/gongshi/widget/TemplateXlsx$Sst;->added:Ljava/lang/StringBuilder;

    const-string v2, "<si><t xml:space=\"preserve\">"

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-static {p1}, Lcn/hgz/gongshi/widget/TemplateXlsx;->access$000(Ljava/lang/String;)Ljava/lang/String;

    move-result-object p1

    invoke-virtual {v1, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    const-string v1, "</t></si>"

    invoke-virtual {p1, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 46
    return v0
.end method

.method write()Ljava/lang/String;
    .locals 5

    .line 49
    iget-object v0, p0, Lcn/hgz/gongshi/widget/TemplateXlsx$Sst;->added:Ljava/lang/StringBuilder;

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->length()I

    move-result v0

    if-nez v0, :cond_0

    iget-object v0, p0, Lcn/hgz/gongshi/widget/TemplateXlsx$Sst;->xml:Ljava/lang/String;

    return-object v0

    .line 50
    :cond_0
    iget-object v0, p0, Lcn/hgz/gongshi/widget/TemplateXlsx$Sst;->xml:Ljava/lang/String;

    new-instance v1, Ljava/lang/StringBuilder;

    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    iget-object v2, p0, Lcn/hgz/gongshi/widget/TemplateXlsx$Sst;->added:Ljava/lang/StringBuilder;

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    move-result-object v1

    const-string v2, "</sst>"

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    invoke-virtual {v0, v2, v1}, Ljava/lang/String;->replace(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Ljava/lang/String;

    move-result-object v0

    .line 51
    iget v1, p0, Lcn/hgz/gongshi/widget/TemplateXlsx$Sst;->next:I

    .line 52
    new-instance v2, Ljava/lang/StringBuilder;

    invoke-direct {v2}, Ljava/lang/StringBuilder;-><init>()V

    const-string v3, "<sst$1count=\""

    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    move-result-object v2

    const-string v3, "\""

    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v2

    const-string v4, "<sst([^>]*?)count=\"\\d+\""

    invoke-virtual {v0, v4, v2}, Ljava/lang/String;->replaceFirst(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object v0

    .line 53
    new-instance v2, Ljava/lang/StringBuilder;

    invoke-direct {v2}, Ljava/lang/StringBuilder;-><init>()V

    const-string v4, "<sst$1uniqueCount=\""

    invoke-virtual {v2, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    const-string v2, "<sst([^>]*?)uniqueCount=\"\\d+\""

    invoke-virtual {v0, v2, v1}, Ljava/lang/String;->replaceFirst(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object v0

    .line 54
    return-object v0
.end method
