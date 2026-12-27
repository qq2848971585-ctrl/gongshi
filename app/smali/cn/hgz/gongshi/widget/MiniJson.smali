.class public final Lcn/hgz/gongshi/widget/MiniJson;
.super Ljava/lang/Object;
.source "MiniJson.java"


# instance fields
.field private i:I

.field private final s:Ljava/lang/String;


# direct methods
.method private constructor <init>(Ljava/lang/String;)V
    .locals 0

    .line 13
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lcn/hgz/gongshi/widget/MiniJson;->s:Ljava/lang/String;

    const/4 p1, 0x0

    iput p1, p0, Lcn/hgz/gongshi/widget/MiniJson;->i:I

    return-void
.end method

.method public static arr(Ljava/lang/Object;)Ljava/util/List;
    .locals 1
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "(",
            "Ljava/lang/Object;",
            ")",
            "Ljava/util/List<",
            "Ljava/lang/Object;",
            ">;"
        }
    .end annotation

    .line 192
    instance-of v0, p0, Ljava/util/List;

    if-eqz v0, :cond_0

    check-cast p0, Ljava/util/List;

    goto :goto_0

    :cond_0
    new-instance p0, Ljava/util/ArrayList;

    invoke-direct {p0}, Ljava/util/ArrayList;-><init>()V

    :goto_0
    return-object p0
.end method

.method private array()Ljava/util/List;
    .locals 4
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "()",
            "Ljava/util/List<",
            "Ljava/lang/Object;",
            ">;"
        }
    .end annotation

    .line 70
    new-instance v0, Ljava/util/ArrayList;

    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 71
    iget v1, p0, Lcn/hgz/gongshi/widget/MiniJson;->i:I

    add-int/lit8 v1, v1, 0x1

    iput v1, p0, Lcn/hgz/gongshi/widget/MiniJson;->i:I

    invoke-direct {p0}, Lcn/hgz/gongshi/widget/MiniJson;->ws()V

    .line 72
    iget v1, p0, Lcn/hgz/gongshi/widget/MiniJson;->i:I

    iget-object v2, p0, Lcn/hgz/gongshi/widget/MiniJson;->s:Ljava/lang/String;

    invoke-virtual {v2}, Ljava/lang/String;->length()I

    move-result v2

    const/16 v3, 0x5d

    if-ge v1, v2, :cond_0

    iget-object v1, p0, Lcn/hgz/gongshi/widget/MiniJson;->s:Ljava/lang/String;

    iget v2, p0, Lcn/hgz/gongshi/widget/MiniJson;->i:I

    invoke-virtual {v1, v2}, Ljava/lang/String;->charAt(I)C

    move-result v1

    if-ne v1, v3, :cond_0

    iget v1, p0, Lcn/hgz/gongshi/widget/MiniJson;->i:I

    add-int/lit8 v1, v1, 0x1

    iput v1, p0, Lcn/hgz/gongshi/widget/MiniJson;->i:I

    return-object v0

    .line 74
    :cond_0
    :goto_0
    invoke-direct {p0}, Lcn/hgz/gongshi/widget/MiniJson;->ws()V

    .line 75
    invoke-direct {p0}, Lcn/hgz/gongshi/widget/MiniJson;->value()Ljava/lang/Object;

    move-result-object v1

    invoke-interface {v0, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 76
    invoke-direct {p0}, Lcn/hgz/gongshi/widget/MiniJson;->ws()V

    .line 77
    iget-object v1, p0, Lcn/hgz/gongshi/widget/MiniJson;->s:Ljava/lang/String;

    iget v2, p0, Lcn/hgz/gongshi/widget/MiniJson;->i:I

    invoke-virtual {v1, v2}, Ljava/lang/String;->charAt(I)C

    move-result v1

    .line 78
    const/16 v2, 0x2c

    if-ne v1, v2, :cond_1

    iget v1, p0, Lcn/hgz/gongshi/widget/MiniJson;->i:I

    add-int/lit8 v1, v1, 0x1

    iput v1, p0, Lcn/hgz/gongshi/widget/MiniJson;->i:I

    goto :goto_0

    .line 79
    :cond_1
    if-ne v1, v3, :cond_2

    iget v1, p0, Lcn/hgz/gongshi/widget/MiniJson;->i:I

    add-int/lit8 v1, v1, 0x1

    iput v1, p0, Lcn/hgz/gongshi/widget/MiniJson;->i:I

    return-object v0

    .line 80
    :cond_2
    new-instance v0, Ljava/lang/IllegalArgumentException;

    new-instance v1, Ljava/lang/StringBuilder;

    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    const-string v2, "expect , or ] at "

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    iget v2, p0, Lcn/hgz/gongshi/widget/MiniJson;->i:I

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    throw v0
.end method

.method public static bool(Ljava/util/Map;Ljava/lang/String;Z)Z
    .locals 0
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "(",
            "Ljava/util/Map<",
            "Ljava/lang/String;",
            "Ljava/lang/Object;",
            ">;",
            "Ljava/lang/String;",
            "Z)Z"
        }
    .end annotation

    .line 206
    invoke-interface {p0, p1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object p0

    .line 207
    instance-of p1, p0, Ljava/lang/Boolean;

    if-eqz p1, :cond_0

    check-cast p0, Ljava/lang/Boolean;

    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    move-result p2

    :cond_0
    return p2
.end method

.method private expect(Ljava/lang/String;)V
    .locals 3

    .line 46
    iget-object v0, p0, Lcn/hgz/gongshi/widget/MiniJson;->s:Ljava/lang/String;

    iget v1, p0, Lcn/hgz/gongshi/widget/MiniJson;->i:I

    invoke-virtual {v0, p1, v1}, Ljava/lang/String;->startsWith(Ljava/lang/String;I)Z

    move-result v0

    if-eqz v0, :cond_0

    .line 47
    iget v0, p0, Lcn/hgz/gongshi/widget/MiniJson;->i:I

    invoke-virtual {p1}, Ljava/lang/String;->length()I

    move-result p1

    add-int/2addr v0, p1

    iput v0, p0, Lcn/hgz/gongshi/widget/MiniJson;->i:I

    .line 48
    return-void

    .line 46
    :cond_0
    new-instance v0, Ljava/lang/IllegalArgumentException;

    new-instance v1, Ljava/lang/StringBuilder;

    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    const-string v2, "expect "

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    const-string v1, " at "

    invoke-virtual {p1, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    iget v1, p0, Lcn/hgz/gongshi/widget/MiniJson;->i:I

    invoke-virtual {p1, v1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    move-result-object p1

    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    invoke-direct {v0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    throw v0
.end method

.method public static num(Ljava/util/Map;Ljava/lang/String;D)D
    .locals 0
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "(",
            "Ljava/util/Map<",
            "Ljava/lang/String;",
            "Ljava/lang/Object;",
            ">;",
            "Ljava/lang/String;",
            "D)D"
        }
    .end annotation

    .line 196
    invoke-interface {p0, p1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object p0

    .line 197
    instance-of p1, p0, Ljava/lang/Number;

    if-eqz p1, :cond_0

    check-cast p0, Ljava/lang/Number;

    invoke-virtual {p0}, Ljava/lang/Number;->doubleValue()D

    move-result-wide p2

    :cond_0
    return-wide p2
.end method

.method private number()Ljava/lang/Double;
    .locals 4

    .line 111
    iget v0, p0, Lcn/hgz/gongshi/widget/MiniJson;->i:I

    .line 112
    :goto_0
    iget v1, p0, Lcn/hgz/gongshi/widget/MiniJson;->i:I

    iget-object v2, p0, Lcn/hgz/gongshi/widget/MiniJson;->s:Ljava/lang/String;

    invoke-virtual {v2}, Ljava/lang/String;->length()I

    move-result v2

    if-ge v1, v2, :cond_2

    .line 113
    iget-object v1, p0, Lcn/hgz/gongshi/widget/MiniJson;->s:Ljava/lang/String;

    iget v2, p0, Lcn/hgz/gongshi/widget/MiniJson;->i:I

    invoke-virtual {v1, v2}, Ljava/lang/String;->charAt(I)C

    move-result v1

    .line 114
    const/16 v2, 0x30

    if-lt v1, v2, :cond_0

    const/16 v2, 0x39

    if-le v1, v2, :cond_1

    :cond_0
    const/16 v2, 0x2d

    if-eq v1, v2, :cond_1

    const/16 v2, 0x2b

    if-eq v1, v2, :cond_1

    const/16 v2, 0x2e

    if-eq v1, v2, :cond_1

    const/16 v2, 0x65

    if-eq v1, v2, :cond_1

    const/16 v2, 0x45

    if-ne v1, v2, :cond_2

    :cond_1
    iget v1, p0, Lcn/hgz/gongshi/widget/MiniJson;->i:I

    add-int/lit8 v1, v1, 0x1

    iput v1, p0, Lcn/hgz/gongshi/widget/MiniJson;->i:I

    .line 116
    goto :goto_0

    .line 117
    :cond_2
    iget v1, p0, Lcn/hgz/gongshi/widget/MiniJson;->i:I

    if-eq v0, v1, :cond_3

    .line 118
    iget-object v2, p0, Lcn/hgz/gongshi/widget/MiniJson;->s:Ljava/lang/String;

    invoke-virtual {v2, v0, v1}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    move-result-object v0

    invoke-static {v0}, Ljava/lang/Double;->parseDouble(Ljava/lang/String;)D

    move-result-wide v0

    invoke-static {v0, v1}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;

    move-result-object v0

    return-object v0

    .line 117
    :cond_3
    new-instance v1, Ljava/lang/IllegalArgumentException;

    new-instance v2, Ljava/lang/StringBuilder;

    invoke-direct {v2}, Ljava/lang/StringBuilder;-><init>()V

    const-string v3, "bad value at "

    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    invoke-direct {v1, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    throw v1
.end method

.method public static obj(Ljava/lang/Object;)Ljava/util/Map;
    .locals 1
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "(",
            "Ljava/lang/Object;",
            ")",
            "Ljava/util/Map<",
            "Ljava/lang/String;",
            "Ljava/lang/Object;",
            ">;"
        }
    .end annotation

    .line 187
    instance-of v0, p0, Ljava/util/Map;

    if-eqz v0, :cond_0

    check-cast p0, Ljava/util/Map;

    goto :goto_0

    :cond_0
    new-instance p0, Ljava/util/LinkedHashMap;

    invoke-direct {p0}, Ljava/util/LinkedHashMap;-><init>()V

    :goto_0
    return-object p0
.end method

.method private object()Ljava/util/Map;
    .locals 5
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "()",
            "Ljava/util/Map<",
            "Ljava/lang/String;",
            "Ljava/lang/Object;",
            ">;"
        }
    .end annotation

    .line 51
    new-instance v0, Ljava/util/LinkedHashMap;

    invoke-direct {v0}, Ljava/util/LinkedHashMap;-><init>()V

    .line 52
    iget v1, p0, Lcn/hgz/gongshi/widget/MiniJson;->i:I

    add-int/lit8 v1, v1, 0x1

    iput v1, p0, Lcn/hgz/gongshi/widget/MiniJson;->i:I

    invoke-direct {p0}, Lcn/hgz/gongshi/widget/MiniJson;->ws()V

    .line 53
    iget v1, p0, Lcn/hgz/gongshi/widget/MiniJson;->i:I

    iget-object v2, p0, Lcn/hgz/gongshi/widget/MiniJson;->s:Ljava/lang/String;

    invoke-virtual {v2}, Ljava/lang/String;->length()I

    move-result v2

    const/16 v3, 0x7d

    if-ge v1, v2, :cond_0

    iget-object v1, p0, Lcn/hgz/gongshi/widget/MiniJson;->s:Ljava/lang/String;

    iget v2, p0, Lcn/hgz/gongshi/widget/MiniJson;->i:I

    invoke-virtual {v1, v2}, Ljava/lang/String;->charAt(I)C

    move-result v1

    if-ne v1, v3, :cond_0

    iget v1, p0, Lcn/hgz/gongshi/widget/MiniJson;->i:I

    add-int/lit8 v1, v1, 0x1

    iput v1, p0, Lcn/hgz/gongshi/widget/MiniJson;->i:I

    return-object v0

    .line 55
    :cond_0
    :goto_0
    invoke-direct {p0}, Lcn/hgz/gongshi/widget/MiniJson;->ws()V

    .line 56
    invoke-direct {p0}, Lcn/hgz/gongshi/widget/MiniJson;->string()Ljava/lang/String;

    move-result-object v1

    .line 57
    invoke-direct {p0}, Lcn/hgz/gongshi/widget/MiniJson;->ws()V

    .line 58
    iget-object v2, p0, Lcn/hgz/gongshi/widget/MiniJson;->s:Ljava/lang/String;

    iget v4, p0, Lcn/hgz/gongshi/widget/MiniJson;->i:I

    invoke-virtual {v2, v4}, Ljava/lang/String;->charAt(I)C

    move-result v2

    const/16 v4, 0x3a

    if-ne v2, v4, :cond_3

    .line 59
    iget v2, p0, Lcn/hgz/gongshi/widget/MiniJson;->i:I

    add-int/lit8 v2, v2, 0x1

    iput v2, p0, Lcn/hgz/gongshi/widget/MiniJson;->i:I

    invoke-direct {p0}, Lcn/hgz/gongshi/widget/MiniJson;->ws()V

    .line 60
    invoke-direct {p0}, Lcn/hgz/gongshi/widget/MiniJson;->value()Ljava/lang/Object;

    move-result-object v2

    invoke-interface {v0, v1, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 61
    invoke-direct {p0}, Lcn/hgz/gongshi/widget/MiniJson;->ws()V

    .line 62
    iget-object v1, p0, Lcn/hgz/gongshi/widget/MiniJson;->s:Ljava/lang/String;

    iget v2, p0, Lcn/hgz/gongshi/widget/MiniJson;->i:I

    invoke-virtual {v1, v2}, Ljava/lang/String;->charAt(I)C

    move-result v1

    .line 63
    const/16 v2, 0x2c

    if-ne v1, v2, :cond_1

    iget v1, p0, Lcn/hgz/gongshi/widget/MiniJson;->i:I

    add-int/lit8 v1, v1, 0x1

    iput v1, p0, Lcn/hgz/gongshi/widget/MiniJson;->i:I

    goto :goto_0

    .line 64
    :cond_1
    if-ne v1, v3, :cond_2

    iget v1, p0, Lcn/hgz/gongshi/widget/MiniJson;->i:I

    add-int/lit8 v1, v1, 0x1

    iput v1, p0, Lcn/hgz/gongshi/widget/MiniJson;->i:I

    return-object v0

    .line 65
    :cond_2
    new-instance v0, Ljava/lang/IllegalArgumentException;

    new-instance v1, Ljava/lang/StringBuilder;

    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    const-string v2, "expect , or } at "

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    iget v2, p0, Lcn/hgz/gongshi/widget/MiniJson;->i:I

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    throw v0

    .line 58
    :cond_3
    new-instance v0, Ljava/lang/IllegalArgumentException;

    new-instance v1, Ljava/lang/StringBuilder;

    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    const-string v2, "expect : at "

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    iget v2, p0, Lcn/hgz/gongshi/widget/MiniJson;->i:I

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    throw v0
.end method

.method public static parse(Ljava/lang/String;)Ljava/lang/Object;
    .locals 3

    .line 16
    new-instance v0, Lcn/hgz/gongshi/widget/MiniJson;

    invoke-direct {v0, p0}, Lcn/hgz/gongshi/widget/MiniJson;-><init>(Ljava/lang/String;)V

    .line 17
    invoke-direct {v0}, Lcn/hgz/gongshi/widget/MiniJson;->ws()V

    .line 18
    invoke-direct {v0}, Lcn/hgz/gongshi/widget/MiniJson;->value()Ljava/lang/Object;

    move-result-object v1

    .line 19
    invoke-direct {v0}, Lcn/hgz/gongshi/widget/MiniJson;->ws()V

    .line 20
    iget v2, v0, Lcn/hgz/gongshi/widget/MiniJson;->i:I

    invoke-virtual {p0}, Ljava/lang/String;->length()I

    move-result p0

    if-ne v2, p0, :cond_0

    .line 21
    return-object v1

    .line 20
    :cond_0
    new-instance p0, Ljava/lang/IllegalArgumentException;

    new-instance v1, Ljava/lang/StringBuilder;

    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    const-string v2, "trailing data at "

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    iget v0, v0, Lcn/hgz/gongshi/widget/MiniJson;->i:I

    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    invoke-direct {p0, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    throw p0
.end method

.method private static quote(Ljava/lang/StringBuilder;Ljava/lang/String;)V
    .locals 5

    .line 166
    const/16 v0, 0x22

    invoke-virtual {p0, v0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 167
    const/4 v1, 0x0

    const/4 v2, 0x0

    :goto_0
    invoke-virtual {p1}, Ljava/lang/String;->length()I

    move-result v3

    if-ge v2, v3, :cond_1

    .line 168
    invoke-virtual {p1, v2}, Ljava/lang/String;->charAt(I)C

    move-result v3

    .line 169
    sparse-switch v3, :sswitch_data_0

    .line 176
    const/16 v4, 0x20

    if-ge v3, v4, :cond_0

    const/4 v4, 0x1

    new-array v4, v4, [Ljava/lang/Object;

    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v3

    aput-object v3, v4, v1

    const-string v3, "\\u%04x"

    invoke-static {v3, v4}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v3

    invoke-virtual {p0, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    goto :goto_1

    .line 171
    :sswitch_0
    const-string v3, "\\\\"

    invoke-virtual {p0, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    goto :goto_1

    .line 170
    :sswitch_1
    const-string v3, "\\\""

    invoke-virtual {p0, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    goto :goto_1

    .line 173
    :sswitch_2
    const-string v3, "\\r"

    invoke-virtual {p0, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    goto :goto_1

    .line 172
    :sswitch_3
    const-string v3, "\\n"

    invoke-virtual {p0, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    goto :goto_1

    .line 174
    :sswitch_4
    const-string v3, "\\t"

    invoke-virtual {p0, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    goto :goto_1

    .line 177
    :cond_0
    invoke-virtual {p0, v3}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 167
    :goto_1
    add-int/lit8 v2, v2, 0x1

    goto :goto_0

    .line 180
    :cond_1
    invoke-virtual {p0, v0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 181
    return-void

    nop

    :sswitch_data_0
    .sparse-switch
        0x9 -> :sswitch_4
        0xa -> :sswitch_3
        0xd -> :sswitch_2
        0x22 -> :sswitch_1
        0x5c -> :sswitch_0
    .end sparse-switch
.end method

.method public static str(Ljava/util/Map;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
    .locals 0
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "(",
            "Ljava/util/Map<",
            "Ljava/lang/String;",
            "Ljava/lang/Object;",
            ">;",
            "Ljava/lang/String;",
            "Ljava/lang/String;",
            ")",
            "Ljava/lang/String;"
        }
    .end annotation

    .line 201
    invoke-interface {p0, p1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object p0

    .line 202
    if-nez p0, :cond_0

    goto :goto_0

    :cond_0
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object p2

    :goto_0
    return-object p2
.end method

.method private string()Ljava/lang/String;
    .locals 5

    .line 85
    iget-object v0, p0, Lcn/hgz/gongshi/widget/MiniJson;->s:Ljava/lang/String;

    iget v1, p0, Lcn/hgz/gongshi/widget/MiniJson;->i:I

    invoke-virtual {v0, v1}, Ljava/lang/String;->charAt(I)C

    move-result v0

    const/16 v1, 0x22

    if-ne v0, v1, :cond_3

    .line 86
    iget v0, p0, Lcn/hgz/gongshi/widget/MiniJson;->i:I

    add-int/lit8 v0, v0, 0x1

    iput v0, p0, Lcn/hgz/gongshi/widget/MiniJson;->i:I

    .line 87
    new-instance v0, Ljava/lang/StringBuilder;

    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 88
    :goto_0
    iget v2, p0, Lcn/hgz/gongshi/widget/MiniJson;->i:I

    iget-object v3, p0, Lcn/hgz/gongshi/widget/MiniJson;->s:Ljava/lang/String;

    invoke-virtual {v3}, Ljava/lang/String;->length()I

    move-result v3

    if-ge v2, v3, :cond_2

    .line 89
    iget-object v2, p0, Lcn/hgz/gongshi/widget/MiniJson;->s:Ljava/lang/String;

    iget v3, p0, Lcn/hgz/gongshi/widget/MiniJson;->i:I

    add-int/lit8 v4, v3, 0x1

    iput v4, p0, Lcn/hgz/gongshi/widget/MiniJson;->i:I

    invoke-virtual {v2, v3}, Ljava/lang/String;->charAt(I)C

    move-result v2

    .line 90
    if-ne v2, v1, :cond_0

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    return-object v0

    .line 91
    :cond_0
    const/16 v3, 0x5c

    if-ne v2, v3, :cond_1

    .line 92
    iget-object v2, p0, Lcn/hgz/gongshi/widget/MiniJson;->s:Ljava/lang/String;

    iget v3, p0, Lcn/hgz/gongshi/widget/MiniJson;->i:I

    add-int/lit8 v4, v3, 0x1

    iput v4, p0, Lcn/hgz/gongshi/widget/MiniJson;->i:I

    invoke-virtual {v2, v3}, Ljava/lang/String;->charAt(I)C

    move-result v2

    .line 93
    sparse-switch v2, :sswitch_data_0

    .line 103
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    goto :goto_1

    .line 100
    :sswitch_0
    iget-object v2, p0, Lcn/hgz/gongshi/widget/MiniJson;->s:Ljava/lang/String;

    iget v3, p0, Lcn/hgz/gongshi/widget/MiniJson;->i:I

    add-int/lit8 v4, v3, 0x4

    invoke-virtual {v2, v3, v4}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    move-result-object v2

    const/16 v3, 0x10

    invoke-static {v2, v3}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;I)I

    move-result v2

    int-to-char v2, v2

    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 101
    iget v2, p0, Lcn/hgz/gongshi/widget/MiniJson;->i:I

    add-int/lit8 v2, v2, 0x4

    iput v2, p0, Lcn/hgz/gongshi/widget/MiniJson;->i:I

    .line 102
    goto :goto_1

    .line 95
    :sswitch_1
    const/16 v2, 0x9

    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    goto :goto_1

    .line 96
    :sswitch_2
    const/16 v2, 0xd

    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    goto :goto_1

    .line 94
    :sswitch_3
    const/16 v2, 0xa

    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    goto :goto_1

    .line 98
    :sswitch_4
    const/16 v2, 0xc

    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    goto :goto_1

    .line 97
    :sswitch_5
    const/16 v2, 0x8

    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 105
    :goto_1
    goto :goto_2

    :cond_1
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 106
    :goto_2
    goto :goto_0

    .line 107
    :cond_2
    new-instance v0, Ljava/lang/IllegalArgumentException;

    const-string v1, "unterminated string"

    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    throw v0

    .line 85
    :cond_3
    new-instance v0, Ljava/lang/IllegalArgumentException;

    new-instance v1, Ljava/lang/StringBuilder;

    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    const-string v2, "expect string at "

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    iget v2, p0, Lcn/hgz/gongshi/widget/MiniJson;->i:I

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    throw v0

    nop

    :sswitch_data_0
    .sparse-switch
        0x62 -> :sswitch_5
        0x66 -> :sswitch_4
        0x6e -> :sswitch_3
        0x72 -> :sswitch_2
        0x74 -> :sswitch_1
        0x75 -> :sswitch_0
    .end sparse-switch
.end method

.method public static stringify(Ljava/lang/Object;)Ljava/lang/String;
    .locals 1

    .line 124
    new-instance v0, Ljava/lang/StringBuilder;

    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 125
    invoke-static {v0, p0}, Lcn/hgz/gongshi/widget/MiniJson;->write(Ljava/lang/StringBuilder;Ljava/lang/Object;)V

    .line 126
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p0

    return-object p0
.end method

.method private value()Ljava/lang/Object;
    .locals 2

    .line 32
    iget v0, p0, Lcn/hgz/gongshi/widget/MiniJson;->i:I

    iget-object v1, p0, Lcn/hgz/gongshi/widget/MiniJson;->s:Ljava/lang/String;

    invoke-virtual {v1}, Ljava/lang/String;->length()I

    move-result v1

    if-ge v0, v1, :cond_0

    .line 33
    iget-object v0, p0, Lcn/hgz/gongshi/widget/MiniJson;->s:Ljava/lang/String;

    iget v1, p0, Lcn/hgz/gongshi/widget/MiniJson;->i:I

    invoke-virtual {v0, v1}, Ljava/lang/String;->charAt(I)C

    move-result v0

    .line 34
    sparse-switch v0, :sswitch_data_0

    .line 41
    invoke-direct {p0}, Lcn/hgz/gongshi/widget/MiniJson;->number()Ljava/lang/Double;

    move-result-object v0

    return-object v0

    .line 35
    :sswitch_0
    invoke-direct {p0}, Lcn/hgz/gongshi/widget/MiniJson;->object()Ljava/util/Map;

    move-result-object v0

    return-object v0

    .line 38
    :sswitch_1
    const-string v0, "true"

    invoke-direct {p0, v0}, Lcn/hgz/gongshi/widget/MiniJson;->expect(Ljava/lang/String;)V

    sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    return-object v0

    .line 40
    :sswitch_2
    const-string v0, "null"

    invoke-direct {p0, v0}, Lcn/hgz/gongshi/widget/MiniJson;->expect(Ljava/lang/String;)V

    const/4 v0, 0x0

    return-object v0

    .line 39
    :sswitch_3
    const-string v0, "false"

    invoke-direct {p0, v0}, Lcn/hgz/gongshi/widget/MiniJson;->expect(Ljava/lang/String;)V

    sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    return-object v0

    .line 36
    :sswitch_4
    invoke-direct {p0}, Lcn/hgz/gongshi/widget/MiniJson;->array()Ljava/util/List;

    move-result-object v0

    return-object v0

    .line 37
    :sswitch_5
    invoke-direct {p0}, Lcn/hgz/gongshi/widget/MiniJson;->string()Ljava/lang/String;

    move-result-object v0

    return-object v0

    .line 32
    :cond_0
    new-instance v0, Ljava/lang/IllegalArgumentException;

    const-string v1, "unexpected end"

    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    throw v0

    :sswitch_data_0
    .sparse-switch
        0x22 -> :sswitch_5
        0x5b -> :sswitch_4
        0x66 -> :sswitch_3
        0x6e -> :sswitch_2
        0x74 -> :sswitch_1
        0x7b -> :sswitch_0
    .end sparse-switch
.end method

.method private static write(Ljava/lang/StringBuilder;Ljava/lang/Object;)V
    .locals 6

    .line 130
    if-nez p1, :cond_0

    const-string p1, "null"

    invoke-virtual {p0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    return-void

    .line 131
    :cond_0
    instance-of v0, p1, Ljava/lang/String;

    if-eqz v0, :cond_1

    check-cast p1, Ljava/lang/String;

    invoke-static {p0, p1}, Lcn/hgz/gongshi/widget/MiniJson;->quote(Ljava/lang/StringBuilder;Ljava/lang/String;)V

    return-void

    .line 132
    :cond_1
    instance-of v0, p1, Ljava/lang/Boolean;

    if-eqz v0, :cond_2

    invoke-virtual {p1}, Ljava/lang/Object;->toString()Ljava/lang/String;

    move-result-object p1

    invoke-virtual {p0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    return-void

    .line 133
    :cond_2
    instance-of v0, p1, Ljava/lang/Number;

    if-eqz v0, :cond_4

    .line 134
    check-cast p1, Ljava/lang/Number;

    invoke-virtual {p1}, Ljava/lang/Number;->doubleValue()D

    move-result-wide v0

    .line 135
    invoke-static {v0, v1}, Ljava/lang/Math;->rint(D)D

    move-result-wide v2

    cmpl-double p1, v0, v2

    if-nez p1, :cond_3

    invoke-static {v0, v1}, Ljava/lang/Math;->abs(D)D

    move-result-wide v2

    const-wide v4, 0x430c6bf526340000L    # 1.0E15

    cmpg-double p1, v2, v4

    if-gez p1, :cond_3

    double-to-long v0, v0

    invoke-virtual {p0, v0, v1}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    goto :goto_0

    .line 136
    :cond_3
    invoke-virtual {p0, v0, v1}, Ljava/lang/StringBuilder;->append(D)Ljava/lang/StringBuilder;

    .line 137
    :goto_0
    return-void

    .line 139
    :cond_4
    instance-of v0, p1, Ljava/util/Map;

    const/16 v1, 0x2c

    const/4 v2, 0x0

    if-eqz v0, :cond_7

    .line 140
    const/16 v0, 0x7b

    invoke-virtual {p0, v0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 141
    nop

    .line 142
    check-cast p1, Ljava/util/Map;

    invoke-interface {p1}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    move-result-object p1

    invoke-interface {p1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    move-result-object p1

    const/4 v0, 0x1

    :goto_1
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    move-result v3

    if-eqz v3, :cond_6

    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v3

    check-cast v3, Ljava/util/Map$Entry;

    .line 143
    if-nez v0, :cond_5

    invoke-virtual {p0, v1}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 144
    :cond_5
    nop

    .line 145
    invoke-interface {v3}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    move-result-object v0

    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v0

    invoke-static {p0, v0}, Lcn/hgz/gongshi/widget/MiniJson;->quote(Ljava/lang/StringBuilder;Ljava/lang/String;)V

    .line 146
    const/16 v0, 0x3a

    invoke-virtual {p0, v0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 147
    invoke-interface {v3}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    move-result-object v0

    invoke-static {p0, v0}, Lcn/hgz/gongshi/widget/MiniJson;->write(Ljava/lang/StringBuilder;Ljava/lang/Object;)V

    .line 148
    const/4 v0, 0x0

    goto :goto_1

    .line 149
    :cond_6
    const/16 p1, 0x7d

    invoke-virtual {p0, p1}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 150
    return-void

    .line 152
    :cond_7
    instance-of v0, p1, Ljava/util/List;

    if-eqz v0, :cond_a

    .line 153
    const/16 v0, 0x5b

    invoke-virtual {p0, v0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 154
    check-cast p1, Ljava/util/List;

    .line 155
    nop

    :goto_2
    invoke-interface {p1}, Ljava/util/List;->size()I

    move-result v0

    if-ge v2, v0, :cond_9

    .line 156
    if-lez v2, :cond_8

    invoke-virtual {p0, v1}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 157
    :cond_8
    invoke-interface {p1, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v0

    invoke-static {p0, v0}, Lcn/hgz/gongshi/widget/MiniJson;->write(Ljava/lang/StringBuilder;Ljava/lang/Object;)V

    .line 155
    add-int/lit8 v2, v2, 0x1

    goto :goto_2

    .line 159
    :cond_9
    const/16 p1, 0x5d

    invoke-virtual {p0, p1}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 160
    return-void

    .line 162
    :cond_a
    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object p1

    invoke-static {p0, p1}, Lcn/hgz/gongshi/widget/MiniJson;->quote(Ljava/lang/StringBuilder;Ljava/lang/String;)V

    .line 163
    return-void
.end method

.method private ws()V
    .locals 2

    .line 25
    nop

    :goto_0
    iget v0, p0, Lcn/hgz/gongshi/widget/MiniJson;->i:I

    iget-object v1, p0, Lcn/hgz/gongshi/widget/MiniJson;->s:Ljava/lang/String;

    invoke-virtual {v1}, Ljava/lang/String;->length()I

    move-result v1

    if-ge v0, v1, :cond_1

    .line 26
    iget-object v0, p0, Lcn/hgz/gongshi/widget/MiniJson;->s:Ljava/lang/String;

    iget v1, p0, Lcn/hgz/gongshi/widget/MiniJson;->i:I

    invoke-virtual {v0, v1}, Ljava/lang/String;->charAt(I)C

    move-result v0

    .line 27
    const/16 v1, 0x20

    if-eq v0, v1, :cond_0

    const/16 v1, 0xa

    if-eq v0, v1, :cond_0

    const/16 v1, 0xd

    if-eq v0, v1, :cond_0

    const/16 v1, 0x9

    if-ne v0, v1, :cond_1

    :cond_0
    iget v0, p0, Lcn/hgz/gongshi/widget/MiniJson;->i:I

    add-int/lit8 v0, v0, 0x1

    iput v0, p0, Lcn/hgz/gongshi/widget/MiniJson;->i:I

    .line 28
    goto :goto_0

    .line 29
    :cond_1
    return-void
.end method
