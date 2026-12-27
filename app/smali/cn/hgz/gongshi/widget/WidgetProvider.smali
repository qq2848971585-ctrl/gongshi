.class public Lcn/hgz/gongshi/widget/WidgetProvider;
.super Landroid/appwidget/AppWidgetProvider;
.source "WidgetProvider.java"


# static fields
.field public static final ACTION_QUICK:Ljava/lang/String; = "cn.hgz.gongshi.widget.QUICK"

.field static final CHIP_VALUES:[I

.field public static final EXTRA_H:Ljava/lang/String; = "h"

.field public static final EXTRA_OP:Ljava/lang/String; = "op"


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 31
    const/4 v0, 0x6

    new-array v0, v0, [I

    fill-array-data v0, :array_0

    sput-object v0, Lcn/hgz/gongshi/widget/WidgetProvider;->CHIP_VALUES:[I

    return-void

    nop

    :array_0
    .array-data 4
        0x7
        0x8
        0x9
        0xa
        0xb
        0xc
    .end array-data
.end method

.method public constructor <init>()V
    .locals 0

    .line 25
    invoke-direct {p0}, Landroid/appwidget/AppWidgetProvider;-><init>()V

    return-void
.end method

.method private static accentInk(Landroid/content/Context;)I
    .locals 1

    .line 213
    invoke-virtual {p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    move-result-object p0

    const v0, 0x7f010004

    invoke-virtual {p0, v0}, Landroid/content/res/Resources;->getColor(I)I

    move-result p0

    return p0
.end method

.method static isDark(Landroid/content/Context;)Z
    .locals 1

    .line 208
    invoke-virtual {p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    move-result-object p0

    invoke-virtual {p0}, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;

    move-result-object p0

    iget p0, p0, Landroid/content/res/Configuration;->uiMode:I

    and-int/lit8 p0, p0, 0x30

    .line 209
    const/16 v0, 0x20

    if-ne p0, v0, :cond_0

    const/4 p0, 0x1

    goto :goto_0

    :cond_0
    const/4 p0, 0x0

    :goto_0
    return p0
.end method

.method static layoutFor(II)I
    .locals 1

    .line 176
    add-int/lit8 p0, p0, 0x1e

    int-to-float p0, p0

    const/high16 v0, 0x428c0000    # 70.0f

    div-float/2addr p0, v0

    invoke-static {p0}, Ljava/lang/Math;->round(F)I

    move-result p0

    .line 177
    add-int/lit8 p1, p1, 0x1e

    int-to-float p1, p1

    div-float/2addr p1, v0

    invoke-static {p1}, Ljava/lang/Math;->round(F)I

    move-result p1

    .line 178
    const/4 v0, 0x2

    if-gt p1, v0, :cond_0

    if-gt p0, v0, :cond_0

    const p0, 0x7f040005

    return p0

    .line 179
    :cond_0
    if-gt p1, v0, :cond_1

    const p0, 0x7f040002

    return p0

    .line 180
    :cond_1
    const p0, 0x7f040001

    return p0
.end method

.method private static minimal(Landroid/content/Context;)Landroid/widget/RemoteViews;
    .locals 7

    .line 185
    new-instance v0, Landroid/widget/RemoteViews;

    invoke-virtual {p0}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    move-result-object v1

    const v2, 0x7f040003

    invoke-direct {v0, v1, v2}, Landroid/widget/RemoteViews;-><init>(Ljava/lang/String;I)V

    .line 186
    invoke-static {p0}, Lcn/hgz/gongshi/widget/WidgetStore;->snapshot(Landroid/content/Context;)Ljava/util/Map;

    move-result-object v1

    .line 187
    const-wide/16 v2, 0x0

    if-nez v1, :cond_0

    move-wide v4, v2

    goto :goto_0

    :cond_0
    const-string v4, "todayH"

    invoke-static {v1, v4, v2, v3}, Lcn/hgz/gongshi/widget/MiniJson;->num(Ljava/util/Map;Ljava/lang/String;D)D

    move-result-wide v4

    .line 188
    :goto_0
    if-eqz v1, :cond_1

    cmpl-double v6, v4, v2

    if-lez v6, :cond_1

    invoke-static {v4, v5}, Lcn/hgz/gongshi/widget/WidgetProvider;->trim(D)Ljava/lang/String;

    move-result-object v2

    goto :goto_1

    :cond_1
    const-string v2, "\u2014"

    :goto_1
    const v3, 0x7f030028

    invoke-virtual {v0, v3, v2}, Landroid/widget/RemoteViews;->setTextViewText(ILjava/lang/CharSequence;)V

    .line 189
    if-nez v1, :cond_2

    const v1, 0x7f060006

    invoke-virtual {p0, v1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    move-result-object v1

    goto :goto_2

    :cond_2
    const-string v1, "h"

    :goto_2
    const v2, 0x7f030029

    invoke-virtual {v0, v2, v1}, Landroid/widget/RemoteViews;->setTextViewText(ILjava/lang/CharSequence;)V

    .line 190
    new-instance v1, Landroid/content/Intent;

    const-class v2, Lcn/hgz/gongshi/MainActivity;

    invoke-direct {v1, p0, v2}, Landroid/content/Intent;-><init>(Landroid/content/Context;Ljava/lang/Class;)V

    .line 191
    const/high16 v2, 0x10000000

    invoke-virtual {v1, v2}, Landroid/content/Intent;->addFlags(I)Landroid/content/Intent;

    .line 192
    const/16 v2, 0x63

    const/high16 v3, 0xc000000

    invoke-static {p0, v2, v1, v3}, Landroid/app/PendingIntent;->getActivity(Landroid/content/Context;ILandroid/content/Intent;I)Landroid/app/PendingIntent;

    move-result-object p0

    .line 194
    const v1, 0x7f03002a

    invoke-virtual {v0, v1, p0}, Landroid/widget/RemoteViews;->setOnClickPendingIntent(ILandroid/app/PendingIntent;)V

    .line 195
    return-object v0
.end method

.method static money(D)Ljava/lang/String;
    .locals 4

    .line 222
    const-wide/high16 v0, 0x4059000000000000L    # 100.0

    div-double/2addr p0, v0

    .line 223
    new-instance v0, Ljava/lang/StringBuilder;

    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    const-string v1, "\u00a5"

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    sget-object v1, Ljava/util/Locale;->US:Ljava/util/Locale;

    const/4 v2, 0x1

    new-array v2, v2, [Ljava/lang/Object;

    const/4 v3, 0x0

    invoke-static {p0, p1}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;

    move-result-object p0

    aput-object p0, v2, v3

    const-string p0, "%,.2f"

    invoke-static {v1, p0, v2}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    move-result-object p0

    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p0

    invoke-virtual {p0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p0

    return-object p0
.end method

.method private static quickIntent(Landroid/content/Context;ILjava/lang/String;DI)Landroid/app/PendingIntent;
    .locals 2

    .line 199
    new-instance v0, Landroid/content/Intent;

    const-class v1, Lcn/hgz/gongshi/widget/QuickAddReceiver;

    invoke-direct {v0, p0, v1}, Landroid/content/Intent;-><init>(Landroid/content/Context;Ljava/lang/Class;)V

    .line 200
    const-string v1, "cn.hgz.gongshi.widget.QUICK"

    invoke-virtual {v0, v1}, Landroid/content/Intent;->setAction(Ljava/lang/String;)Landroid/content/Intent;

    .line 201
    const-string v1, "op"

    invoke-virtual {v0, v1, p2}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;

    .line 202
    const-string p2, "h"

    invoke-virtual {v0, p2, p3, p4}, Landroid/content/Intent;->putExtra(Ljava/lang/String;D)Landroid/content/Intent;

    .line 203
    mul-int/lit8 p1, p1, 0x64

    add-int/2addr p1, p5

    const/high16 p2, 0xc000000

    invoke-static {p0, p1, v0, p2}, Landroid/app/PendingIntent;->getBroadcast(Landroid/content/Context;ILandroid/content/Intent;I)Landroid/app/PendingIntent;

    move-result-object p0

    return-object p0
.end method

.method public static refreshAll(Landroid/content/Context;)V
    .locals 8

    .line 47
    invoke-static {p0}, Landroid/appwidget/AppWidgetManager;->getInstance(Landroid/content/Context;)Landroid/appwidget/AppWidgetManager;

    move-result-object v0

    .line 48
    const/4 v1, 0x3

    new-array v2, v1, [Ljava/lang/Class;

    const-class v3, Lcn/hgz/gongshi/widget/WidgetSmall;

    const/4 v4, 0x0

    aput-object v3, v2, v4

    const/4 v3, 0x1

    const-class v5, Lcn/hgz/gongshi/widget/WidgetMedium;

    aput-object v5, v2, v3

    const/4 v3, 0x2

    const-class v5, Lcn/hgz/gongshi/widget/WidgetLarge;

    aput-object v5, v2, v3

    .line 49
    const/4 v3, 0x0

    :goto_0
    if-ge v3, v1, :cond_1

    .line 50
    new-instance v5, Landroid/content/ComponentName;

    aget-object v6, v2, v3

    invoke-direct {v5, p0, v6}, Landroid/content/ComponentName;-><init>(Landroid/content/Context;Ljava/lang/Class;)V

    .line 51
    invoke-virtual {v0, v5}, Landroid/appwidget/AppWidgetManager;->getAppWidgetIds(Landroid/content/ComponentName;)[I

    move-result-object v5

    .line 53
    const/4 v6, 0x0

    :goto_1
    array-length v7, v5

    if-ge v6, v7, :cond_0

    aget v7, v5, v6

    invoke-static {p0, v0, v7, v4}, Lcn/hgz/gongshi/widget/WidgetProvider;->updateOne(Landroid/content/Context;Landroid/appwidget/AppWidgetManager;II)V

    add-int/lit8 v6, v6, 0x1

    goto :goto_1

    .line 49
    :cond_0
    add-int/lit8 v3, v3, 0x1

    goto :goto_0

    .line 55
    :cond_1
    return-void
.end method

.method static today()Ljava/lang/String;
    .locals 3

    .line 227
    new-instance v0, Ljava/text/SimpleDateFormat;

    const-string v1, "yyyy-MM-dd"

    sget-object v2, Ljava/util/Locale;->US:Ljava/util/Locale;

    invoke-direct {v0, v1, v2}, Ljava/text/SimpleDateFormat;-><init>(Ljava/lang/String;Ljava/util/Locale;)V

    new-instance v1, Ljava/util/Date;

    invoke-direct {v1}, Ljava/util/Date;-><init>()V

    invoke-virtual {v0, v1}, Ljava/text/SimpleDateFormat;->format(Ljava/util/Date;)Ljava/lang/String;

    move-result-object v0

    return-object v0
.end method

.method static trim(D)Ljava/lang/String;
    .locals 5

    .line 217
    invoke-static {p0, p1}, Ljava/lang/Math;->rint(D)D

    move-result-wide v0

    sub-double v0, p0, v0

    invoke-static {v0, v1}, Ljava/lang/Math;->abs(D)D

    move-result-wide v0

    const-wide v2, 0x3fa999999999999aL    # 0.05

    cmpg-double v4, v0, v2

    if-gez v4, :cond_0

    invoke-static {p0, p1}, Ljava/lang/Math;->rint(D)D

    move-result-wide p0

    double-to-long p0, p0

    invoke-static {p0, p1}, Ljava/lang/String;->valueOf(J)Ljava/lang/String;

    move-result-object p0

    return-object p0

    .line 218
    :cond_0
    sget-object v0, Ljava/util/Locale;->US:Ljava/util/Locale;

    const/4 v1, 0x1

    new-array v1, v1, [Ljava/lang/Object;

    const/4 v2, 0x0

    invoke-static {p0, p1}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;

    move-result-object p0

    aput-object p0, v1, v2

    const-string p0, "%.1f"

    invoke-static {v0, p0, v1}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    move-result-object p0

    return-object p0
.end method

.method static updateOne(Landroid/content/Context;Landroid/appwidget/AppWidgetManager;II)V
    .locals 25

    .line 59
    move-object/from16 v7, p0

    move-object/from16 v8, p1

    move/from16 v9, p2

    invoke-virtual/range {p1 .. p2}, Landroid/appwidget/AppWidgetManager;->getAppWidgetOptions(I)Landroid/os/Bundle;

    move-result-object v0

    .line 60
    const-string v1, "appWidgetMinWidth"

    const/16 v2, 0xfa

    invoke-virtual {v0, v1, v2}, Landroid/os/Bundle;->getInt(Ljava/lang/String;I)I

    move-result v1

    .line 61
    const-string v3, "appWidgetMinHeight"

    invoke-virtual {v0, v3, v2}, Landroid/os/Bundle;->getInt(Ljava/lang/String;I)I

    move-result v0

    .line 64
    const v2, 0x7f040002

    if-lez v1, :cond_1

    if-gtz v0, :cond_0

    goto :goto_0

    .line 68
    :cond_0
    invoke-static {v1, v0}, Lcn/hgz/gongshi/widget/WidgetProvider;->layoutFor(II)I

    move-result v3

    move v10, v3

    goto :goto_2

    .line 66
    :cond_1
    :goto_0
    if-eqz p3, :cond_2

    move/from16 v3, p3

    goto :goto_1

    :cond_2
    const v3, 0x7f040002

    :goto_1
    move v10, v3

    .line 71
    :goto_2
    new-instance v11, Landroid/widget/RemoteViews;

    invoke-virtual/range {p0 .. p0}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    move-result-object v3

    invoke-direct {v11, v3, v10}, Landroid/widget/RemoteViews;-><init>(Ljava/lang/String;I)V

    .line 72
    invoke-static/range {p0 .. p0}, Lcn/hgz/gongshi/widget/WidgetStore;->snapshot(Landroid/content/Context;)Ljava/util/Map;

    move-result-object v3

    .line 73
    invoke-static/range {p0 .. p0}, Lcn/hgz/gongshi/widget/WidgetProvider;->isDark(Landroid/content/Context;)Z

    move-result v4

    .line 75
    const-wide/16 v5, 0x0

    if-nez v3, :cond_3

    move-wide v12, v5

    goto :goto_3

    :cond_3
    const-string v12, "todayH"

    invoke-static {v3, v12, v5, v6}, Lcn/hgz/gongshi/widget/MiniJson;->num(Ljava/util/Map;Ljava/lang/String;D)D

    move-result-wide v12

    .line 76
    :goto_3
    if-eqz v3, :cond_4

    const/16 v16, 0x1

    goto :goto_4

    :cond_4
    const/16 v16, 0x0

    .line 78
    :goto_4
    if-eqz v16, :cond_5

    cmpl-double v17, v12, v5

    if-lez v17, :cond_5

    invoke-static {v12, v13}, Lcn/hgz/gongshi/widget/WidgetProvider;->trim(D)Ljava/lang/String;

    move-result-object v17

    goto :goto_5

    :cond_5
    const-string v17, "\u2014"

    :goto_5
    move-object/from16 v14, v17

    const v15, 0x7f030028

    invoke-virtual {v11, v15, v14}, Landroid/widget/RemoteViews;->setTextViewText(ILjava/lang/CharSequence;)V

    .line 79
    const v14, 0x7f030029

    const-string v15, "h"

    invoke-virtual {v11, v14, v15}, Landroid/widget/RemoteViews;->setTextViewText(ILjava/lang/CharSequence;)V

    .line 81
    const-string v14, "month"

    const v5, 0x7f040001

    if-eq v10, v2, :cond_7

    if-ne v10, v5, :cond_6

    goto :goto_6

    :cond_6
    move-wide/from16 v23, v12

    goto/16 :goto_8

    .line 83
    :cond_7
    :goto_6
    if-nez v16, :cond_8

    const v6, 0x7f060006

    invoke-virtual {v7, v6}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    move-result-object v6

    move-wide/from16 v23, v12

    goto/16 :goto_7

    .line 84
    :cond_8
    const-string v6, " \u5929"

    const-string v5, "days"

    const-string v8, " h \u00b7 "

    const-string v9, "\u672c\u6708 "

    if-ne v10, v2, :cond_9

    .line 85
    invoke-interface {v3, v14}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v21

    invoke-static/range {v21 .. v21}, Lcn/hgz/gongshi/widget/MiniJson;->obj(Ljava/lang/Object;)Ljava/util/Map;

    move-result-object v2

    .line 86
    new-instance v7, Ljava/lang/StringBuilder;

    invoke-direct {v7}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {v7, v9}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v7

    move-wide/from16 v23, v12

    const-wide/16 v12, 0x0

    invoke-static {v2, v15, v12, v13}, Lcn/hgz/gongshi/widget/MiniJson;->num(Ljava/util/Map;Ljava/lang/String;D)D

    move-result-wide v18

    invoke-static/range {v18 .. v19}, Lcn/hgz/gongshi/widget/WidgetProvider;->trim(D)Ljava/lang/String;

    move-result-object v9

    invoke-virtual {v7, v9}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v7

    invoke-virtual {v7, v8}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v7

    .line 87
    invoke-static {v2, v5, v12, v13}, Lcn/hgz/gongshi/widget/MiniJson;->num(Ljava/util/Map;Ljava/lang/String;D)D

    move-result-wide v8

    invoke-static {v8, v9}, Ljava/lang/Math;->round(D)J

    move-result-wide v8

    long-to-int v2, v8

    invoke-virtual {v7, v2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    move-result-object v2

    invoke-virtual {v2, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v6

    .line 88
    goto :goto_7

    .line 89
    :cond_9
    move-wide/from16 v23, v12

    invoke-interface {v3, v14}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v2

    invoke-static {v2}, Lcn/hgz/gongshi/widget/MiniJson;->obj(Ljava/lang/Object;)Ljava/util/Map;

    move-result-object v2

    .line 90
    const-string v7, "yearAgg"

    invoke-interface {v3, v7}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v7

    invoke-static {v7}, Lcn/hgz/gongshi/widget/MiniJson;->obj(Ljava/lang/Object;)Ljava/util/Map;

    .line 91
    new-instance v7, Ljava/lang/StringBuilder;

    invoke-direct {v7}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {v7, v9}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v7

    const-wide/16 v12, 0x0

    invoke-static {v2, v15, v12, v13}, Lcn/hgz/gongshi/widget/MiniJson;->num(Ljava/util/Map;Ljava/lang/String;D)D

    move-result-wide v18

    invoke-static/range {v18 .. v19}, Lcn/hgz/gongshi/widget/WidgetProvider;->trim(D)Ljava/lang/String;

    move-result-object v9

    invoke-virtual {v7, v9}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v7

    invoke-virtual {v7, v8}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v7

    .line 92
    invoke-static {v2, v5, v12, v13}, Lcn/hgz/gongshi/widget/MiniJson;->num(Ljava/util/Map;Ljava/lang/String;D)D

    move-result-wide v8

    invoke-static {v8, v9}, Ljava/lang/Math;->round(D)J

    move-result-wide v8

    long-to-int v2, v8

    invoke-virtual {v7, v2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    move-result-object v2

    invoke-virtual {v2, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v6

    .line 94
    :goto_7
    const v2, 0x7f030027

    invoke-virtual {v11, v2, v6}, Landroid/widget/RemoteViews;->setTextViewText(ILjava/lang/CharSequence;)V

    .line 97
    :goto_8
    const v2, 0x7f040002

    if-ne v10, v2, :cond_d

    .line 98
    nop

    .line 99
    if-eqz v16, :cond_c

    .line 100
    invoke-interface {v3, v14}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v2

    invoke-static {v2}, Lcn/hgz/gongshi/widget/MiniJson;->obj(Ljava/lang/Object;)Ljava/util/Map;

    move-result-object v2

    .line 101
    const-wide/16 v5, 0x0

    invoke-static {v2, v15, v5, v6}, Lcn/hgz/gongshi/widget/MiniJson;->num(Ljava/util/Map;Ljava/lang/String;D)D

    move-result-wide v5

    .line 102
    nop

    .line 103
    const-string v2, "months"

    invoke-interface {v3, v2}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v2

    invoke-static {v2}, Lcn/hgz/gongshi/widget/MiniJson;->arr(Ljava/lang/Object;)Ljava/util/List;

    move-result-object v2

    .line 104
    const-wide/high16 v7, 0x3ff0000000000000L    # 1.0

    move-wide v12, v7

    const/4 v9, 0x0

    :goto_9
    invoke-interface {v2}, Ljava/util/List;->size()I

    move-result v14

    if-ge v9, v14, :cond_b

    .line 105
    invoke-interface {v2, v9}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v14

    .line 106
    instance-of v15, v14, Ljava/lang/Number;

    if-eqz v15, :cond_a

    check-cast v14, Ljava/lang/Number;

    invoke-virtual {v14}, Ljava/lang/Number;->doubleValue()D

    move-result-wide v14

    invoke-static {v12, v13, v14, v15}, Ljava/lang/Math;->max(DD)D

    move-result-wide v12

    .line 104
    :cond_a
    add-int/lit8 v9, v9, 0x1

    goto :goto_9

    .line 108
    :cond_b
    div-double/2addr v5, v12

    invoke-static {v7, v8, v5, v6}, Ljava/lang/Math;->min(DD)D

    move-result-wide v5

    const-wide/high16 v7, 0x4059000000000000L    # 100.0

    mul-double v5, v5, v7

    invoke-static {v5, v6}, Ljava/lang/Math;->round(D)J

    move-result-wide v5

    long-to-int v2, v5

    goto :goto_a

    .line 99
    :cond_c
    const/4 v2, 0x0

    .line 110
    :goto_a
    const v5, 0x7f030008

    const/16 v6, 0x64

    const/4 v7, 0x0

    invoke-virtual {v11, v5, v6, v2, v7}, Landroid/widget/RemoteViews;->setProgressBar(IIIZ)V

    goto :goto_b

    .line 97
    :cond_d
    const/4 v7, 0x0

    .line 113
    :goto_b
    const v5, 0x7f040001

    if-ne v10, v5, :cond_e

    .line 114
    invoke-virtual/range {p0 .. p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    move-result-object v2

    invoke-virtual {v2}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    move-result-object v2

    iget v2, v2, Landroid/util/DisplayMetrics;->density:F

    .line 115
    invoke-static {v1, v0}, Ljava/lang/Math;->min(II)I

    move-result v0

    int-to-float v0, v0

    mul-float v0, v0, v2

    const v1, 0x3f4ccccd    # 0.8f

    mul-float v0, v0, v1

    float-to-int v0, v0

    .line 116
    const/16 v1, 0x12c

    invoke-static {v1, v0}, Ljava/lang/Math;->min(II)I

    move-result v0

    const/16 v1, 0x8c

    invoke-static {v1, v0}, Ljava/lang/Math;->max(II)I

    move-result v0

    .line 117
    invoke-static {v3, v0, v4}, Lcn/hgz/gongshi/widget/RingRenderer;->render(Ljava/util/Map;IZ)Landroid/graphics/Bitmap;

    move-result-object v0

    .line 118
    const v1, 0x7f030024

    invoke-virtual {v11, v1, v0}, Landroid/widget/RemoteViews;->setImageViewBitmap(ILandroid/graphics/Bitmap;)V

    .line 122
    :cond_e
    const/4 v0, 0x6

    new-array v8, v0, [I

    fill-array-data v8, :array_0

    .line 123
    const v9, 0x7f040005

    const/4 v12, -0x1

    const v13, 0x7f020005

    const v14, 0x7f020004

    const-string v15, "setBackgroundResource"

    const-wide v17, 0x3fa999999999999aL    # 0.05

    if-eq v10, v9, :cond_13

    .line 124
    const/4 v6, 0x0

    :goto_c
    if-ge v6, v0, :cond_12

    .line 125
    sget-object v1, Lcn/hgz/gongshi/widget/WidgetProvider;->CHIP_VALUES:[I

    aget v1, v1, v6

    .line 126
    aget v2, v8, v6

    invoke-static {v1}, Ljava/lang/String;->valueOf(I)Ljava/lang/String;

    move-result-object v3

    invoke-virtual {v11, v2, v3}, Landroid/widget/RemoteViews;->setTextViewText(ILjava/lang/CharSequence;)V

    .line 127
    if-eqz v16, :cond_f

    int-to-double v2, v1

    sub-double v2, v23, v2

    invoke-static {v2, v3}, Ljava/lang/Math;->abs(D)D

    move-result-wide v2

    cmpg-double v4, v2, v17

    if-gez v4, :cond_f

    const/4 v2, 0x1

    goto :goto_d

    :cond_f
    const/4 v2, 0x0

    .line 128
    :goto_d
    aget v3, v8, v6

    .line 129
    if-eqz v2, :cond_10

    const v4, 0x7f020005

    goto :goto_e

    :cond_10
    const v4, 0x7f020004

    .line 128
    :goto_e
    invoke-virtual {v11, v3, v15, v4}, Landroid/widget/RemoteViews;->setInt(ILjava/lang/String;I)V

    .line 130
    aget v3, v8, v6

    if-eqz v2, :cond_11

    const/4 v2, -0x1

    goto :goto_f

    :cond_11
    invoke-static/range {p0 .. p0}, Lcn/hgz/gongshi/widget/WidgetProvider;->accentInk(Landroid/content/Context;)I

    move-result v2

    :goto_f
    invoke-virtual {v11, v3, v2}, Landroid/widget/RemoteViews;->setTextColor(II)V

    .line 131
    aget v4, v8, v6

    const-string v3, "set"

    int-to-double v1, v1

    move-wide/from16 v19, v1

    move-object/from16 v1, p0

    move/from16 v2, p2

    move v0, v4

    const v7, 0x7f040001

    move-wide/from16 v4, v19

    move/from16 v19, v6

    invoke-static/range {v1 .. v6}, Lcn/hgz/gongshi/widget/WidgetProvider;->quickIntent(Landroid/content/Context;ILjava/lang/String;DI)Landroid/app/PendingIntent;

    move-result-object v1

    invoke-virtual {v11, v0, v1}, Landroid/widget/RemoteViews;->setOnClickPendingIntent(ILandroid/app/PendingIntent;)V

    .line 124
    add-int/lit8 v6, v19, 0x1

    const/4 v0, 0x6

    const v5, 0x7f040001

    const/4 v7, 0x0

    goto :goto_c

    :cond_12
    const v7, 0x7f040001

    goto :goto_10

    .line 123
    :cond_13
    const v7, 0x7f040001

    .line 135
    :goto_10
    if-ne v10, v9, :cond_1a

    .line 136
    if-eqz v16, :cond_14

    const-wide/high16 v0, 0x4020000000000000L    # 8.0

    sub-double v0, v23, v0

    invoke-static {v0, v1}, Ljava/lang/Math;->abs(D)D

    move-result-wide v0

    cmpg-double v2, v0, v17

    if-gez v2, :cond_14

    const/4 v0, 0x1

    goto :goto_11

    :cond_14
    const/4 v0, 0x0

    .line 137
    :goto_11
    if-eqz v16, :cond_15

    const-wide/high16 v1, 0x4026000000000000L    # 11.0

    sub-double v1, v23, v1

    invoke-static {v1, v2}, Ljava/lang/Math;->abs(D)D

    move-result-wide v1

    cmpg-double v3, v1, v17

    if-gez v3, :cond_15

    const/16 v22, 0x1

    goto :goto_12

    :cond_15
    const/16 v22, 0x0

    .line 138
    :goto_12
    nop

    .line 139
    if-eqz v0, :cond_16

    const v1, 0x7f020005

    goto :goto_13

    :cond_16
    const v1, 0x7f020004

    .line 138
    :goto_13
    const v8, 0x7f030026

    invoke-virtual {v11, v8, v15, v1}, Landroid/widget/RemoteViews;->setInt(ILjava/lang/String;I)V

    .line 140
    if-eqz v0, :cond_17

    const/4 v0, -0x1

    goto :goto_14

    :cond_17
    invoke-static/range {p0 .. p0}, Lcn/hgz/gongshi/widget/WidgetProvider;->accentInk(Landroid/content/Context;)I

    move-result v0

    :goto_14
    invoke-virtual {v11, v8, v0}, Landroid/widget/RemoteViews;->setTextColor(II)V

    .line 141
    nop

    .line 142
    if-eqz v22, :cond_18

    goto :goto_15

    :cond_18
    const v13, 0x7f020004

    .line 141
    :goto_15
    const v0, 0x7f030025

    invoke-virtual {v11, v0, v15, v13}, Landroid/widget/RemoteViews;->setInt(ILjava/lang/String;I)V

    .line 143
    if-eqz v22, :cond_19

    goto :goto_16

    :cond_19
    invoke-static/range {p0 .. p0}, Lcn/hgz/gongshi/widget/WidgetProvider;->accentInk(Landroid/content/Context;)I

    move-result v12

    :goto_16
    invoke-virtual {v11, v0, v12}, Landroid/widget/RemoteViews;->setTextColor(II)V

    .line 144
    const-string v3, "set"

    const-wide/high16 v4, 0x4020000000000000L    # 8.0

    const/16 v6, 0x14

    move-object/from16 v1, p0

    move/from16 v2, p2

    invoke-static/range {v1 .. v6}, Lcn/hgz/gongshi/widget/WidgetProvider;->quickIntent(Landroid/content/Context;ILjava/lang/String;DI)Landroid/app/PendingIntent;

    move-result-object v1

    invoke-virtual {v11, v8, v1}, Landroid/widget/RemoteViews;->setOnClickPendingIntent(ILandroid/app/PendingIntent;)V

    .line 145
    const-string v3, "set"

    const-wide/high16 v4, 0x4026000000000000L    # 11.0

    const/16 v6, 0x15

    move-object/from16 v1, p0

    invoke-static/range {v1 .. v6}, Lcn/hgz/gongshi/widget/WidgetProvider;->quickIntent(Landroid/content/Context;ILjava/lang/String;DI)Landroid/app/PendingIntent;

    move-result-object v1

    invoke-virtual {v11, v0, v1}, Landroid/widget/RemoteViews;->setOnClickPendingIntent(ILandroid/app/PendingIntent;)V

    .line 148
    :cond_1a
    const/high16 v0, 0x10000000

    if-ne v10, v7, :cond_1b

    .line 149
    new-instance v1, Landroid/content/Intent;

    const-class v2, Lcn/hgz/gongshi/widget/QuickInputActivity;

    move-object/from16 v3, p0

    invoke-direct {v1, v3, v2}, Landroid/content/Intent;-><init>(Landroid/content/Context;Ljava/lang/Class;)V

    .line 150
    invoke-virtual {v1, v0}, Landroid/content/Intent;->addFlags(I)Landroid/content/Intent;

    .line 151
    move/from16 v2, p2

    mul-int/lit8 v4, v2, 0xa

    add-int/lit8 v4, v4, 0x7

    const/high16 v5, 0xc000000

    invoke-static {v3, v4, v1, v5}, Landroid/app/PendingIntent;->getActivity(Landroid/content/Context;ILandroid/content/Intent;I)Landroid/app/PendingIntent;

    move-result-object v1

    .line 153
    const v4, 0x7f030007

    invoke-virtual {v11, v4, v1}, Landroid/widget/RemoteViews;->setOnClickPendingIntent(ILandroid/app/PendingIntent;)V

    goto :goto_17

    .line 148
    :cond_1b
    move-object/from16 v3, p0

    move/from16 v2, p2

    .line 156
    :goto_17
    new-instance v1, Landroid/content/Intent;

    const-class v4, Lcn/hgz/gongshi/MainActivity;

    invoke-direct {v1, v3, v4}, Landroid/content/Intent;-><init>(Landroid/content/Context;Ljava/lang/Class;)V

    .line 157
    invoke-virtual {v1, v0}, Landroid/content/Intent;->addFlags(I)Landroid/content/Intent;

    .line 158
    mul-int/lit8 v0, v2, 0xa

    const/high16 v4, 0xc000000

    invoke-static {v3, v0, v1, v4}, Landroid/app/PendingIntent;->getActivity(Landroid/content/Context;ILandroid/content/Intent;I)Landroid/app/PendingIntent;

    move-result-object v0

    .line 160
    const v1, 0x7f03002a

    invoke-virtual {v11, v1, v0}, Landroid/widget/RemoteViews;->setOnClickPendingIntent(ILandroid/app/PendingIntent;)V

    .line 163
    move-object/from16 v1, p1

    :try_start_0
    invoke-virtual {v1, v2, v11}, Landroid/appwidget/AppWidgetManager;->updateAppWidget(ILandroid/widget/RemoteViews;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 171
    goto :goto_18

    .line 164
    :catchall_0
    move-exception v0

    move-object v4, v0

    .line 165
    new-instance v0, Ljava/lang/StringBuilder;

    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    const-string v5, "widget bind failed (layout="

    invoke-virtual {v0, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0, v10}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    move-result-object v0

    const-string v5, ")"

    invoke-virtual {v0, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    const-string v5, "gongshi"

    invoke-static {v5, v0, v4}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 167
    :try_start_1
    invoke-static/range {p0 .. p0}, Lcn/hgz/gongshi/widget/WidgetProvider;->minimal(Landroid/content/Context;)Landroid/widget/RemoteViews;

    move-result-object v0

    invoke-virtual {v1, v2, v0}, Landroid/appwidget/AppWidgetManager;->updateAppWidget(ILandroid/widget/RemoteViews;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 170
    goto :goto_18

    .line 168
    :catchall_1
    move-exception v0

    .line 169
    const-string v1, "gongshi"

    const-string v2, "widget minimal fallback failed"

    invoke-static {v1, v2, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 172
    :goto_18
    return-void

    nop

    :array_0
    .array-data 4
        0x7f030000
        0x7f030001
        0x7f030002
        0x7f030003
        0x7f030004
        0x7f030005
    .end array-data
.end method


# virtual methods
.method protected defaultLayout()I
    .locals 1

    .line 34
    const/4 v0, 0x0

    return v0
.end method

.method public onAppWidgetOptionsChanged(Landroid/content/Context;Landroid/appwidget/AppWidgetManager;ILandroid/os/Bundle;)V
    .locals 0

    .line 43
    const/4 p4, 0x0

    invoke-static {p1, p2, p3, p4}, Lcn/hgz/gongshi/widget/WidgetProvider;->updateOne(Landroid/content/Context;Landroid/appwidget/AppWidgetManager;II)V

    .line 44
    return-void
.end method

.method public onUpdate(Landroid/content/Context;Landroid/appwidget/AppWidgetManager;[I)V
    .locals 3

    .line 38
    const/4 v0, 0x0

    :goto_0
    array-length v1, p3

    if-ge v0, v1, :cond_0

    aget v1, p3, v0

    invoke-virtual {p0}, Lcn/hgz/gongshi/widget/WidgetProvider;->defaultLayout()I

    move-result v2

    invoke-static {p1, p2, v1, v2}, Lcn/hgz/gongshi/widget/WidgetProvider;->updateOne(Landroid/content/Context;Landroid/appwidget/AppWidgetManager;II)V

    add-int/lit8 v0, v0, 0x1

    goto :goto_0

    .line 39
    :cond_0
    return-void
.end method
