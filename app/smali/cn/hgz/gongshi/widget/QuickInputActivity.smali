.class public Lcn/hgz/gongshi/widget/QuickInputActivity;
.super Landroid/app/Activity;
.source "QuickInputActivity.java"

# interfaces
.implements Landroid/view/View$OnClickListener;


# instance fields
.field private display:Landroid/widget/TextView;

.field private expr:Landroid/widget/TextView;

.field private input:Ljava/lang/String;

.field private save:Landroid/widget/TextView;


# direct methods
.method public constructor <init>()V
    .locals 1

    .line 16
    invoke-direct {p0}, Landroid/app/Activity;-><init>()V

    .line 21
    const-string v0, ""

    iput-object v0, p0, Lcn/hgz/gongshi/widget/QuickInputActivity;->input:Ljava/lang/String;

    return-void
.end method

.method private commit()V
    .locals 5

    .line 114
    :try_start_0
    iget-object v0, p0, Lcn/hgz/gongshi/widget/QuickInputActivity;->input:Ljava/lang/String;

    invoke-static {v0}, Lcn/hgz/gongshi/widget/Expr;->eval(Ljava/lang/String;)D

    move-result-wide v0
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 117
    nop

    .line 118
    const-wide/16 v2, 0x0

    cmpl-double v4, v0, v2

    if-lez v4, :cond_1

    const-wide/high16 v2, 0x4038000000000000L    # 24.0

    cmpg-double v4, v0, v2

    if-lez v4, :cond_0

    goto :goto_0

    .line 119
    :cond_0
    const-wide/high16 v2, 0x4024000000000000L    # 10.0

    mul-double v0, v0, v2

    invoke-static {v0, v1}, Ljava/lang/Math;->round(D)J

    move-result-wide v0

    long-to-double v0, v0

    div-double/2addr v0, v2

    .line 120
    new-instance v2, Ljava/text/SimpleDateFormat;

    const-string v3, "yyyy-MM-dd"

    sget-object v4, Ljava/util/Locale;->US:Ljava/util/Locale;

    invoke-direct {v2, v3, v4}, Ljava/text/SimpleDateFormat;-><init>(Ljava/lang/String;Ljava/util/Locale;)V

    new-instance v3, Ljava/util/Date;

    invoke-direct {v3}, Ljava/util/Date;-><init>()V

    invoke-virtual {v2, v3}, Ljava/text/SimpleDateFormat;->format(Ljava/util/Date;)Ljava/lang/String;

    move-result-object v2

    .line 121
    const-string v3, "set"

    invoke-static {p0, v3, v2, v0, v1}, Lcn/hgz/gongshi/widget/WidgetStore;->addPending(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;D)V

    .line 122
    invoke-static {p0, v3, v2, v0, v1}, Lcn/hgz/gongshi/widget/WidgetStore;->optimistic(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;D)V

    .line 123
    invoke-static {p0}, Lcn/hgz/gongshi/widget/WidgetProvider;->refreshAll(Landroid/content/Context;)V

    .line 124
    invoke-virtual {p0}, Lcn/hgz/gongshi/widget/QuickInputActivity;->finish()V

    .line 125
    return-void

    .line 118
    :cond_1
    :goto_0
    return-void

    .line 115
    :catch_0
    move-exception v0

    .line 116
    return-void
.end method

.method private currentOperand()Ljava/lang/String;
    .locals 3

    .line 86
    iget-object v0, p0, Lcn/hgz/gongshi/widget/QuickInputActivity;->input:Ljava/lang/String;

    const/16 v1, 0x2b

    invoke-virtual {v0, v1}, Ljava/lang/String;->lastIndexOf(I)I

    move-result v0

    iget-object v1, p0, Lcn/hgz/gongshi/widget/QuickInputActivity;->input:Ljava/lang/String;

    const/16 v2, 0x2d

    invoke-virtual {v1, v2}, Ljava/lang/String;->lastIndexOf(I)I

    move-result v1

    invoke-static {v0, v1}, Ljava/lang/Math;->max(II)I

    move-result v0

    .line 87
    iget-object v1, p0, Lcn/hgz/gongshi/widget/QuickInputActivity;->input:Ljava/lang/String;

    add-int/lit8 v0, v0, 0x1

    invoke-virtual {v1, v0}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    move-result-object v0

    return-object v0
.end method

.method private title()Ljava/lang/String;
    .locals 8

    .line 48
    invoke-static {}, Ljava/util/Calendar;->getInstance()Ljava/util/Calendar;

    move-result-object v0

    .line 49
    const-string v1, "\u65e5"

    const-string v2, "\u4e00"

    const-string v3, "\u4e8c"

    const-string v4, "\u4e09"

    const-string v5, "\u56db"

    const-string v6, "\u4e94"

    const-string v7, "\u516d"

    filled-new-array/range {v1 .. v7}, [Ljava/lang/String;

    move-result-object v1

    .line 50
    new-instance v2, Ljava/lang/StringBuilder;

    invoke-direct {v2}, Ljava/lang/StringBuilder;-><init>()V

    const-string v3, "\u4eca\u5929 \u00b7 "

    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    const/4 v3, 0x2

    invoke-virtual {v0, v3}, Ljava/util/Calendar;->get(I)I

    move-result v3

    add-int/lit8 v3, v3, 0x1

    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    move-result-object v2

    const-string v3, " \u6708 "

    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    const/4 v3, 0x5

    invoke-virtual {v0, v3}, Ljava/util/Calendar;->get(I)I

    move-result v3

    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    move-result-object v2

    const-string v3, " \u65e5 \u5468"

    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    .line 51
    const/4 v3, 0x7

    invoke-virtual {v0, v3}, Ljava/util/Calendar;->get(I)I

    move-result v0

    add-int/lit8 v0, v0, -0x1

    aget-object v0, v1, v0

    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    .line 50
    return-object v0
.end method

.method private static trim(D)Ljava/lang/String;
    .locals 0

    .line 127
    invoke-static {p0, p1}, Lcn/hgz/gongshi/widget/Expr;->trim(D)Ljava/lang/String;

    move-result-object p0

    return-object p0
.end method

.method private update()V
    .locals 7

    .line 91
    iget-object v0, p0, Lcn/hgz/gongshi/widget/QuickInputActivity;->input:Ljava/lang/String;

    invoke-virtual {v0}, Ljava/lang/String;->length()I

    move-result v0

    if-nez v0, :cond_0

    const-string v0, "0"

    goto :goto_0

    :cond_0
    iget-object v0, p0, Lcn/hgz/gongshi/widget/QuickInputActivity;->input:Ljava/lang/String;

    .line 92
    :goto_0
    iget-object v1, p0, Lcn/hgz/gongshi/widget/QuickInputActivity;->display:Landroid/widget/TextView;

    invoke-virtual {v1, v0}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 94
    nop

    .line 95
    nop

    .line 97
    const/4 v0, 0x1

    const-wide/16 v1, 0x0

    const/4 v3, 0x0

    :try_start_0
    iget-object v4, p0, Lcn/hgz/gongshi/widget/QuickInputActivity;->input:Ljava/lang/String;

    invoke-static {v4}, Lcn/hgz/gongshi/widget/Expr;->eval(Ljava/lang/String;)D

    move-result-wide v4
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 98
    cmpl-double v6, v4, v1

    if-lez v6, :cond_1

    const-wide/high16 v1, 0x4038000000000000L    # 24.0

    cmpg-double v6, v4, v1

    if-gtz v6, :cond_1

    const/4 v1, 0x1

    goto :goto_1

    :cond_1
    const/4 v1, 0x0

    .line 101
    :goto_1
    goto :goto_2

    .line 99
    :catch_0
    move-exception v4

    .line 100
    move-wide v4, v1

    const/4 v1, 0x0

    .line 102
    :goto_2
    iget-object v2, p0, Lcn/hgz/gongshi/widget/QuickInputActivity;->input:Ljava/lang/String;

    const/16 v6, 0x2b

    invoke-virtual {v2, v6}, Ljava/lang/String;->indexOf(I)I

    move-result v2

    if-gtz v2, :cond_3

    iget-object v2, p0, Lcn/hgz/gongshi/widget/QuickInputActivity;->input:Ljava/lang/String;

    const/16 v6, 0x2d

    invoke-virtual {v2, v6}, Ljava/lang/String;->indexOf(I)I

    move-result v2

    if-lez v2, :cond_2

    goto :goto_3

    :cond_2
    const/4 v0, 0x0

    .line 103
    :cond_3
    :goto_3
    iget-object v2, p0, Lcn/hgz/gongshi/widget/QuickInputActivity;->expr:Landroid/widget/TextView;

    const-string v3, " h"

    if-eqz v0, :cond_4

    if-eqz v1, :cond_4

    new-instance v0, Ljava/lang/StringBuilder;

    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    const-string v6, "= "

    invoke-virtual {v0, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-static {v4, v5}, Lcn/hgz/gongshi/widget/QuickInputActivity;->trim(D)Ljava/lang/String;

    move-result-object v6

    invoke-virtual {v0, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    goto :goto_4

    :cond_4
    if-eqz v1, :cond_5

    const-string v0, ""

    goto :goto_4

    :cond_5
    const-string v0, "\u8f93\u5165 0\u201324 \u4e4b\u95f4\u7684\u5c0f\u65f6\u6570"

    :goto_4
    invoke-virtual {v2, v0}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 104
    iget-object v0, p0, Lcn/hgz/gongshi/widget/QuickInputActivity;->expr:Landroid/widget/TextView;

    if-eqz v1, :cond_6

    const v2, -0x91979e

    goto :goto_5

    :cond_6
    const v2, -0x10bbbc

    :goto_5
    invoke-virtual {v0, v2}, Landroid/widget/TextView;->setTextColor(I)V

    .line 106
    iget-object v0, p0, Lcn/hgz/gongshi/widget/QuickInputActivity;->save:Landroid/widget/TextView;

    if-eqz v1, :cond_7

    new-instance v2, Ljava/lang/StringBuilder;

    invoke-direct {v2}, Ljava/lang/StringBuilder;-><init>()V

    const-string v6, "\u4fdd\u5b58 \u00b7 "

    invoke-virtual {v2, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    invoke-static {v4, v5}, Lcn/hgz/gongshi/widget/QuickInputActivity;->trim(D)Ljava/lang/String;

    move-result-object v4

    invoke-virtual {v2, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v2

    goto :goto_6

    :cond_7
    const-string v2, "\u4fdd\u5b58"

    :goto_6
    invoke-virtual {v0, v2}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 107
    iget-object v0, p0, Lcn/hgz/gongshi/widget/QuickInputActivity;->save:Landroid/widget/TextView;

    if-eqz v1, :cond_8

    const/high16 v2, 0x3f800000    # 1.0f

    goto :goto_7

    :cond_8
    const v2, 0x3ee66666    # 0.45f

    :goto_7
    invoke-virtual {v0, v2}, Landroid/widget/TextView;->setAlpha(F)V

    .line 108
    iget-object v0, p0, Lcn/hgz/gongshi/widget/QuickInputActivity;->save:Landroid/widget/TextView;

    invoke-virtual {v0, v1}, Landroid/widget/TextView;->setEnabled(Z)V

    .line 109
    return-void
.end method


# virtual methods
.method public onClick(Landroid/view/View;)V
    .locals 4

    .line 56
    invoke-virtual {p1}, Landroid/view/View;->getId()I

    move-result v0

    .line 57
    const v1, 0x7f03000f

    if-ne v0, v1, :cond_0

    invoke-virtual {p0}, Lcn/hgz/gongshi/widget/QuickInputActivity;->finish()V

    return-void

    .line 58
    :cond_0
    const v1, 0x7f030022

    if-ne v0, v1, :cond_1

    invoke-direct {p0}, Lcn/hgz/gongshi/widget/QuickInputActivity;->commit()V

    return-void

    .line 59
    :cond_1
    const v1, 0x7f030021

    if-ne v0, v1, :cond_2

    invoke-virtual {p0}, Lcn/hgz/gongshi/widget/QuickInputActivity;->finish()V

    return-void

    .line 61
    :cond_2
    check-cast p1, Landroid/widget/TextView;

    invoke-virtual {p1}, Landroid/widget/TextView;->getText()Ljava/lang/CharSequence;

    move-result-object p1

    invoke-interface {p1}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    move-result-object p1

    .line 62
    const v1, 0x7f03001d

    const/4 v2, 0x0

    if-ne v0, v1, :cond_3

    .line 63
    iget-object p1, p0, Lcn/hgz/gongshi/widget/QuickInputActivity;->input:Ljava/lang/String;

    invoke-virtual {p1}, Ljava/lang/String;->length()I

    move-result p1

    if-lez p1, :cond_f

    iget-object p1, p0, Lcn/hgz/gongshi/widget/QuickInputActivity;->input:Ljava/lang/String;

    invoke-virtual {p1}, Ljava/lang/String;->length()I

    move-result v0

    add-int/lit8 v0, v0, -0x1

    invoke-virtual {p1, v2, v0}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    move-result-object p1

    iput-object p1, p0, Lcn/hgz/gongshi/widget/QuickInputActivity;->input:Ljava/lang/String;

    goto/16 :goto_5

    .line 64
    :cond_3
    const v1, 0x7f03001c

    if-ne v0, v1, :cond_4

    .line 65
    const-string p1, ""

    iput-object p1, p0, Lcn/hgz/gongshi/widget/QuickInputActivity;->input:Ljava/lang/String;

    goto/16 :goto_5

    .line 66
    :cond_4
    const v1, 0x7f030009

    if-eq v0, v1, :cond_e

    const v1, 0x7f03000a

    if-eq v0, v1, :cond_e

    const v1, 0x7f03000b

    if-eq v0, v1, :cond_e

    const v1, 0x7f03000c

    if-eq v0, v1, :cond_e

    const v1, 0x7f03000d

    if-eq v0, v1, :cond_e

    const v1, 0x7f03000e

    if-ne v0, v1, :cond_5

    goto/16 :goto_4

    .line 69
    :cond_5
    const-string v0, "+"

    invoke-virtual {v0, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v1

    if-nez v1, :cond_9

    const-string v1, "\u2212"

    invoke-virtual {v1, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v1

    if-eqz v1, :cond_6

    goto :goto_0

    .line 75
    :cond_6
    const-string v0, "."

    invoke-virtual {v0, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v1

    if-eqz v1, :cond_8

    .line 76
    invoke-direct {p0}, Lcn/hgz/gongshi/widget/QuickInputActivity;->currentOperand()Ljava/lang/String;

    move-result-object p1

    .line 77
    const/16 v1, 0x2e

    invoke-virtual {p1, v1}, Ljava/lang/String;->indexOf(I)I

    move-result p1

    if-ltz p1, :cond_7

    return-void

    .line 78
    :cond_7
    new-instance p1, Ljava/lang/StringBuilder;

    invoke-direct {p1}, Ljava/lang/StringBuilder;-><init>()V

    iget-object v1, p0, Lcn/hgz/gongshi/widget/QuickInputActivity;->input:Ljava/lang/String;

    invoke-virtual {p1, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    invoke-virtual {p1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    iput-object p1, p0, Lcn/hgz/gongshi/widget/QuickInputActivity;->input:Ljava/lang/String;

    .line 79
    goto/16 :goto_5

    .line 80
    :cond_8
    new-instance v0, Ljava/lang/StringBuilder;

    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    iget-object v1, p0, Lcn/hgz/gongshi/widget/QuickInputActivity;->input:Ljava/lang/String;

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    iput-object p1, p0, Lcn/hgz/gongshi/widget/QuickInputActivity;->input:Ljava/lang/String;

    goto :goto_5

    .line 70
    :cond_9
    :goto_0
    invoke-virtual {v0, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result p1

    if-eqz p1, :cond_a

    goto :goto_1

    :cond_a
    const-string v0, "-"

    .line 71
    :goto_1
    iget-object p1, p0, Lcn/hgz/gongshi/widget/QuickInputActivity;->input:Ljava/lang/String;

    invoke-virtual {p1}, Ljava/lang/String;->length()I

    move-result p1

    if-nez p1, :cond_b

    return-void

    .line 72
    :cond_b
    iget-object p1, p0, Lcn/hgz/gongshi/widget/QuickInputActivity;->input:Ljava/lang/String;

    invoke-virtual {p1}, Ljava/lang/String;->length()I

    move-result v1

    add-int/lit8 v1, v1, -0x1

    invoke-virtual {p1, v1}, Ljava/lang/String;->charAt(I)C

    move-result p1

    .line 73
    const/16 v1, 0x2b

    if-eq p1, v1, :cond_d

    const/16 v1, 0x2d

    if-ne p1, v1, :cond_c

    goto :goto_2

    .line 74
    :cond_c
    new-instance p1, Ljava/lang/StringBuilder;

    invoke-direct {p1}, Ljava/lang/StringBuilder;-><init>()V

    iget-object v1, p0, Lcn/hgz/gongshi/widget/QuickInputActivity;->input:Ljava/lang/String;

    invoke-virtual {p1, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    invoke-virtual {p1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    iput-object p1, p0, Lcn/hgz/gongshi/widget/QuickInputActivity;->input:Ljava/lang/String;

    goto :goto_3

    .line 73
    :cond_d
    :goto_2
    new-instance p1, Ljava/lang/StringBuilder;

    invoke-direct {p1}, Ljava/lang/StringBuilder;-><init>()V

    iget-object v1, p0, Lcn/hgz/gongshi/widget/QuickInputActivity;->input:Ljava/lang/String;

    invoke-virtual {v1}, Ljava/lang/String;->length()I

    move-result v3

    add-int/lit8 v3, v3, -0x1

    invoke-virtual {v1, v2, v3}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    move-result-object v1

    invoke-virtual {p1, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    invoke-virtual {p1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    iput-object p1, p0, Lcn/hgz/gongshi/widget/QuickInputActivity;->input:Ljava/lang/String;

    .line 75
    :goto_3
    goto :goto_5

    .line 68
    :cond_e
    :goto_4
    iput-object p1, p0, Lcn/hgz/gongshi/widget/QuickInputActivity;->input:Ljava/lang/String;

    .line 82
    :cond_f
    :goto_5
    invoke-direct {p0}, Lcn/hgz/gongshi/widget/QuickInputActivity;->update()V

    .line 83
    return-void
.end method

.method protected onCreate(Landroid/os/Bundle;)V
    .locals 3

    .line 25
    invoke-super {p0, p1}, Landroid/app/Activity;->onCreate(Landroid/os/Bundle;)V

    .line 26
    const/4 p1, 0x1

    invoke-virtual {p0, p1}, Lcn/hgz/gongshi/widget/QuickInputActivity;->setFinishOnTouchOutside(Z)V

    .line 27
    const/high16 p1, 0x7f040000

    invoke-virtual {p0, p1}, Lcn/hgz/gongshi/widget/QuickInputActivity;->setContentView(I)V

    .line 29
    const p1, 0x7f030010

    invoke-virtual {p0, p1}, Lcn/hgz/gongshi/widget/QuickInputActivity;->findViewById(I)Landroid/view/View;

    move-result-object p1

    check-cast p1, Landroid/widget/TextView;

    iput-object p1, p0, Lcn/hgz/gongshi/widget/QuickInputActivity;->display:Landroid/widget/TextView;

    .line 30
    const p1, 0x7f030011

    invoke-virtual {p0, p1}, Lcn/hgz/gongshi/widget/QuickInputActivity;->findViewById(I)Landroid/view/View;

    move-result-object p1

    check-cast p1, Landroid/widget/TextView;

    iput-object p1, p0, Lcn/hgz/gongshi/widget/QuickInputActivity;->expr:Landroid/widget/TextView;

    .line 31
    const p1, 0x7f030022

    invoke-virtual {p0, p1}, Lcn/hgz/gongshi/widget/QuickInputActivity;->findViewById(I)Landroid/view/View;

    move-result-object p1

    check-cast p1, Landroid/widget/TextView;

    iput-object p1, p0, Lcn/hgz/gongshi/widget/QuickInputActivity;->save:Landroid/widget/TextView;

    .line 33
    const p1, 0x7f030023

    invoke-virtual {p0, p1}, Lcn/hgz/gongshi/widget/QuickInputActivity;->findViewById(I)Landroid/view/View;

    move-result-object p1

    check-cast p1, Landroid/widget/TextView;

    invoke-direct {p0}, Lcn/hgz/gongshi/widget/QuickInputActivity;->title()Ljava/lang/String;

    move-result-object v0

    invoke-virtual {p1, v0}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 35
    const/16 p1, 0x18

    new-array v0, p1, [I

    fill-array-data v0, :array_0

    .line 42
    const/4 v1, 0x0

    :goto_0
    if-ge v1, p1, :cond_0

    aget v2, v0, v1

    invoke-virtual {p0, v2}, Lcn/hgz/gongshi/widget/QuickInputActivity;->findViewById(I)Landroid/view/View;

    move-result-object v2

    invoke-virtual {v2, p0}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    add-int/lit8 v1, v1, 0x1

    goto :goto_0

    .line 44
    :cond_0
    invoke-direct {p0}, Lcn/hgz/gongshi/widget/QuickInputActivity;->update()V

    .line 45
    return-void

    nop

    :array_0
    .array-data 4
        0x7f030013
        0x7f030014
        0x7f030015
        0x7f030016
        0x7f030017
        0x7f030018
        0x7f030019
        0x7f03001a
        0x7f03001b
        0x7f030012
        0x7f03001e
        0x7f03001d
        0x7f030020
        0x7f03001f
        0x7f03001c
        0x7f030009
        0x7f03000a
        0x7f03000b
        0x7f03000c
        0x7f03000d
        0x7f03000e
        0x7f03000f
        0x7f030022
        0x7f030021
    .end array-data
.end method
