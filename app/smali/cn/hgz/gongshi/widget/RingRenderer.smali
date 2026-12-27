.class public final Lcn/hgz/gongshi/widget/RingRenderer;
.super Ljava/lang/Object;
.source "RingRenderer.java"


# direct methods
.method private constructor <init>()V
    .locals 0

    .line 15
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public static render(Ljava/util/Map;IZ)Landroid/graphics/Bitmap;
    .locals 27
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "(",
            "Ljava/util/Map<",
            "Ljava/lang/String;",
            "Ljava/lang/Object;",
            ">;IZ)",
            "Landroid/graphics/Bitmap;"
        }
    .end annotation

    .line 27
    move-object/from16 v0, p0

    const/16 v1, 0x3c

    move/from16 v2, p1

    if-ge v2, v1, :cond_0

    goto :goto_0

    :cond_0
    move v1, v2

    .line 28
    :goto_0
    const/16 v2, 0xf0

    if-le v1, v2, :cond_1

    const/16 v1, 0xf0

    .line 29
    :cond_1
    sget-object v2, Landroid/graphics/Bitmap$Config;->ARGB_8888:Landroid/graphics/Bitmap$Config;

    invoke-static {v1, v1, v2}, Landroid/graphics/Bitmap;->createBitmap(IILandroid/graphics/Bitmap$Config;)Landroid/graphics/Bitmap;

    move-result-object v2

    .line 30
    new-instance v9, Landroid/graphics/Canvas;

    invoke-direct {v9, v2}, Landroid/graphics/Canvas;-><init>(Landroid/graphics/Bitmap;)V

    .line 31
    const/4 v10, 0x0

    invoke-virtual {v9, v10}, Landroid/graphics/Canvas;->drawColor(I)V

    .line 33
    if-eqz p2, :cond_2

    const v3, -0xc5cfd6

    goto :goto_1

    :cond_2
    const v3, -0x171f2a

    .line 34
    :goto_1
    if-eqz p2, :cond_3

    const v4, -0x2458c

    const v11, -0x2458c

    goto :goto_2

    :cond_3
    const v4, -0x68cea

    const v11, -0x68cea

    .line 35
    :goto_2
    if-eqz p2, :cond_4

    const v4, -0xa1017

    const v12, -0xa1017

    goto :goto_3

    :cond_4
    const v4, -0xe3e6e9

    const v12, -0xe3e6e9

    .line 36
    :goto_3
    if-eqz p2, :cond_5

    const v4, -0x575d62

    const v13, -0x575d62

    goto :goto_4

    :cond_5
    const v4, -0x91979e

    const v13, -0x91979e

    .line 38
    :goto_4
    int-to-float v1, v1

    const v4, 0x3d9374bc    # 0.072f

    mul-float v4, v4, v1

    .line 39
    const/high16 v14, 0x40000000    # 2.0f

    div-float v5, v4, v14

    const v6, 0x3ca3d70a    # 0.02f

    mul-float v6, v6, v1

    add-float/2addr v5, v6

    .line 40
    new-instance v15, Landroid/graphics/RectF;

    sub-float v6, v1, v5

    invoke-direct {v15, v5, v5, v6, v6}, Landroid/graphics/RectF;-><init>(FFFF)V

    .line 42
    new-instance v8, Landroid/graphics/Paint;

    const/4 v7, 0x1

    invoke-direct {v8, v7}, Landroid/graphics/Paint;-><init>(I)V

    .line 43
    sget-object v5, Landroid/graphics/Paint$Style;->STROKE:Landroid/graphics/Paint$Style;

    invoke-virtual {v8, v5}, Landroid/graphics/Paint;->setStyle(Landroid/graphics/Paint$Style;)V

    .line 44
    invoke-virtual {v8, v4}, Landroid/graphics/Paint;->setStrokeWidth(F)V

    .line 45
    invoke-virtual {v8, v3}, Landroid/graphics/Paint;->setColor(I)V

    .line 46
    const/4 v5, 0x0

    const/high16 v6, 0x43b40000    # 360.0f

    const/16 v16, 0x0

    move-object v3, v9

    move-object v4, v15

    const/4 v10, 0x1

    move/from16 v7, v16

    move-object/from16 p2, v8

    invoke-virtual/range {v3 .. v8}, Landroid/graphics/Canvas;->drawArc(Landroid/graphics/RectF;FFZLandroid/graphics/Paint;)V

    .line 48
    nop

    .line 49
    if-nez v0, :cond_6

    const/4 v3, 0x0

    goto :goto_5

    :cond_6
    const-string v3, "months"

    invoke-interface {v0, v3}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v3

    invoke-static {v3}, Lcn/hgz/gongshi/widget/MiniJson;->arr(Ljava/lang/Object;)Ljava/util/List;

    move-result-object v3

    :goto_5
    move-object v8, v3

    .line 50
    const-wide/16 v6, 0x0

    if-eqz v8, :cond_9

    .line 51
    move-wide v4, v6

    const/4 v3, 0x0

    :goto_6
    invoke-interface {v8}, Ljava/util/List;->size()I

    move-result v10

    if-ge v3, v10, :cond_8

    .line 52
    invoke-interface {v8, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v10

    .line 53
    instance-of v14, v10, Ljava/lang/Number;

    if-eqz v14, :cond_7

    check-cast v10, Ljava/lang/Number;

    invoke-virtual {v10}, Ljava/lang/Number;->doubleValue()D

    move-result-wide v17

    add-double v4, v4, v17

    .line 51
    :cond_7
    add-int/lit8 v3, v3, 0x1

    const/4 v10, 0x1

    const/high16 v14, 0x40000000    # 2.0f

    goto :goto_6

    :cond_8
    move-wide/from16 v17, v4

    goto :goto_7

    .line 50
    :cond_9
    move-wide/from16 v17, v6

    .line 57
    :goto_7
    if-eqz v8, :cond_f

    cmpl-double v3, v17, v6

    if-lez v3, :cond_f

    .line 58
    nop

    .line 59
    move-wide v4, v6

    const/4 v3, 0x0

    :goto_8
    invoke-interface {v8}, Ljava/util/List;->size()I

    move-result v10

    if-ge v3, v10, :cond_b

    .line 60
    invoke-interface {v8, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v10

    .line 61
    instance-of v14, v10, Ljava/lang/Number;

    if-eqz v14, :cond_a

    check-cast v10, Ljava/lang/Number;

    invoke-virtual {v10}, Ljava/lang/Number;->doubleValue()D

    move-result-wide v6

    invoke-static {v4, v5, v6, v7}, Ljava/lang/Math;->max(DD)D

    move-result-wide v4

    .line 59
    :cond_a
    add-int/lit8 v3, v3, 0x1

    const-wide/16 v6, 0x0

    goto :goto_8

    .line 63
    :cond_b
    sget-object v3, Landroid/graphics/Paint$Cap;->ROUND:Landroid/graphics/Paint$Cap;

    move-object/from16 v10, p2

    invoke-virtual {v10, v3}, Landroid/graphics/Paint;->setStrokeCap(Landroid/graphics/Paint$Cap;)V

    .line 64
    nop

    .line 65
    const/high16 v3, -0x3d4c0000    # -90.0f

    const/4 v7, 0x0

    const/high16 v14, -0x3d4c0000    # -90.0f

    :goto_9
    invoke-interface {v8}, Ljava/util/List;->size()I

    move-result v3

    if-ge v7, v3, :cond_e

    .line 66
    invoke-interface {v8, v7}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v3

    .line 67
    instance-of v6, v3, Ljava/lang/Number;

    if-nez v6, :cond_c

    const-wide/16 v19, 0x0

    goto :goto_a

    .line 68
    :cond_c
    check-cast v3, Ljava/lang/Number;

    invoke-virtual {v3}, Ljava/lang/Number;->doubleValue()D

    move-result-wide v21

    .line 69
    const-wide/16 v19, 0x0

    cmpg-double v3, v21, v19

    if-gtz v3, :cond_d

    .line 65
    :goto_a
    move/from16 v24, v1

    move-object/from16 v23, v2

    move-wide/from16 v21, v4

    move-object v2, v8

    move v1, v11

    move/from16 v25, v12

    move-wide/from16 v11, v19

    move/from16 v19, v7

    goto :goto_b

    .line 70
    :cond_d
    div-double v23, v21, v17

    const-wide v25, 0x4076800000000000L    # 360.0

    move/from16 p1, v7

    mul-double v6, v23, v25

    double-to-float v7, v6

    .line 71
    const v3, 0x3e23d70a    # 0.16f

    mul-float v3, v3, v7

    const v6, 0x400ccccd    # 2.2f

    invoke-static {v6, v3}, Ljava/lang/Math;->min(FF)F

    move-result v3

    .line 72
    move/from16 v24, v1

    move-object/from16 v23, v2

    const-wide/high16 v1, 0x3ff0000000000000L    # 1.0

    invoke-static {v1, v2, v4, v5}, Ljava/lang/Math;->max(DD)D

    move-result-wide v1

    div-double v21, v21, v1

    const-wide v1, 0x3fdccccccccccccdL    # 0.45

    mul-double v21, v21, v1

    const-wide v1, 0x3fe199999999999aL    # 0.55

    add-double v1, v21, v1

    double-to-float v1, v1

    .line 73
    invoke-static {v11, v1}, Lcn/hgz/gongshi/widget/RingRenderer;->withAlpha(IF)I

    move-result v1

    invoke-virtual {v10, v1}, Landroid/graphics/Paint;->setColor(I)V

    .line 74
    add-float v1, v14, v3

    const/high16 v2, 0x40000000    # 2.0f

    mul-float v3, v3, v2

    sub-float v6, v7, v3

    const/4 v2, 0x0

    move-object v3, v9

    move-wide/from16 v21, v4

    move-object v4, v15

    move v5, v1

    move v1, v11

    move/from16 v25, v12

    move-wide/from16 v11, v19

    move/from16 v19, p1

    move/from16 v20, v7

    move v7, v2

    move-object v2, v8

    move-object v8, v10

    invoke-virtual/range {v3 .. v8}, Landroid/graphics/Canvas;->drawArc(Landroid/graphics/RectF;FFZLandroid/graphics/Paint;)V

    .line 75
    add-float v14, v14, v20

    .line 65
    :goto_b
    add-int/lit8 v7, v19, 0x1

    move v11, v1

    move-object v8, v2

    move-wide/from16 v4, v21

    move-object/from16 v2, v23

    move/from16 v1, v24

    move/from16 v12, v25

    goto/16 :goto_9

    :cond_e
    move/from16 v24, v1

    move-object/from16 v23, v2

    move/from16 v25, v12

    const-wide/16 v11, 0x0

    goto :goto_c

    .line 57
    :cond_f
    move/from16 v24, v1

    move-object/from16 v23, v2

    move/from16 v25, v12

    move-wide v11, v6

    .line 80
    :goto_c
    const-string v1, "yearAgg"

    if-nez v0, :cond_10

    move-wide v6, v11

    goto :goto_d

    :cond_10
    invoke-interface {v0, v1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v2

    invoke-static {v2}, Lcn/hgz/gongshi/widget/MiniJson;->obj(Ljava/lang/Object;)Ljava/util/Map;

    move-result-object v2

    const-string v3, "h"

    invoke-static {v2, v3, v11, v12}, Lcn/hgz/gongshi/widget/MiniJson;->num(Ljava/util/Map;Ljava/lang/String;D)D

    move-result-wide v6

    .line 81
    :goto_d
    if-nez v0, :cond_11

    move-wide v0, v11

    goto :goto_e

    :cond_11
    invoke-interface {v0, v1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v0

    invoke-static {v0}, Lcn/hgz/gongshi/widget/MiniJson;->obj(Ljava/lang/Object;)Ljava/util/Map;

    move-result-object v0

    const-string v1, "days"

    invoke-static {v0, v1, v11, v12}, Lcn/hgz/gongshi/widget/MiniJson;->num(Ljava/util/Map;Ljava/lang/String;D)D

    move-result-wide v0

    .line 83
    :goto_e
    new-instance v2, Landroid/graphics/Paint;

    const/4 v3, 0x1

    invoke-direct {v2, v3}, Landroid/graphics/Paint;-><init>(I)V

    .line 84
    sget-object v4, Landroid/graphics/Typeface;->DEFAULT:Landroid/graphics/Typeface;

    invoke-static {v4, v3}, Landroid/graphics/Typeface;->create(Landroid/graphics/Typeface;I)Landroid/graphics/Typeface;

    move-result-object v3

    invoke-virtual {v2, v3}, Landroid/graphics/Paint;->setTypeface(Landroid/graphics/Typeface;)Landroid/graphics/Typeface;

    .line 85
    sget-object v3, Landroid/graphics/Paint$Align;->CENTER:Landroid/graphics/Paint$Align;

    invoke-virtual {v2, v3}, Landroid/graphics/Paint;->setTextAlign(Landroid/graphics/Paint$Align;)V

    .line 86
    move/from16 v4, v25

    invoke-virtual {v2, v4}, Landroid/graphics/Paint;->setColor(I)V

    .line 87
    const v3, 0x3e3d70a4    # 0.185f

    mul-float v3, v3, v24

    invoke-virtual {v2, v3}, Landroid/graphics/Paint;->setTextSize(F)V

    .line 88
    cmpl-double v3, v17, v11

    if-lez v3, :cond_12

    invoke-static {v6, v7}, Lcn/hgz/gongshi/widget/RingRenderer;->trim(D)Ljava/lang/String;

    move-result-object v4

    goto :goto_f

    :cond_12
    const-string v4, "\u2014"

    .line 89
    :goto_f
    const/high16 v5, 0x40000000    # 2.0f

    div-float v5, v24, v5

    invoke-virtual {v2}, Landroid/graphics/Paint;->getTextSize()F

    move-result v6

    const v7, 0x3dcccccd    # 0.1f

    mul-float v6, v6, v7

    add-float/2addr v6, v5

    invoke-virtual {v9, v4, v5, v6, v2}, Landroid/graphics/Canvas;->drawText(Ljava/lang/String;FFLandroid/graphics/Paint;)V

    .line 91
    sget-object v4, Landroid/graphics/Typeface;->DEFAULT:Landroid/graphics/Typeface;

    invoke-virtual {v2, v4}, Landroid/graphics/Paint;->setTypeface(Landroid/graphics/Typeface;)Landroid/graphics/Typeface;

    .line 92
    invoke-virtual {v2, v13}, Landroid/graphics/Paint;->setColor(I)V

    .line 93
    const v4, 0x3dbe76c9    # 0.093f

    mul-float v4, v4, v24

    invoke-virtual {v2, v4}, Landroid/graphics/Paint;->setTextSize(F)V

    .line 94
    if-lez v3, :cond_13

    new-instance v3, Ljava/lang/StringBuilder;

    invoke-direct {v3}, Ljava/lang/StringBuilder;-><init>()V

    const-string v4, "\u5c0f\u65f6 \u00b7 "

    invoke-virtual {v3, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v3

    invoke-static {v0, v1}, Ljava/lang/Math;->round(D)J

    move-result-wide v0

    long-to-int v1, v0

    invoke-virtual {v3, v1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    move-result-object v0

    const-string v1, " \u5929"

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    goto :goto_10

    :cond_13
    const-string v0, "\u5f00\u59cb\u8bb0\u5f55"

    .line 95
    :goto_10
    const v1, 0x3e4ccccd    # 0.2f

    mul-float v1, v1, v24

    add-float/2addr v1, v5

    invoke-virtual {v9, v0, v5, v1, v2}, Landroid/graphics/Canvas;->drawText(Ljava/lang/String;FFLandroid/graphics/Paint;)V

    .line 97
    return-object v23
.end method

.method private static trim(D)Ljava/lang/String;
    .locals 5

    .line 101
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

    .line 102
    :cond_0
    const/4 v0, 0x1

    new-array v0, v0, [Ljava/lang/Object;

    const/4 v1, 0x0

    invoke-static {p0, p1}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;

    move-result-object p0

    aput-object p0, v0, v1

    const-string p0, "%.1f"

    invoke-static {p0, v0}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    move-result-object p0

    return-object p0
.end method

.method private static withAlpha(IF)I
    .locals 1

    .line 18
    const/high16 v0, 0x437f0000    # 255.0f

    mul-float p1, p1, v0

    float-to-int p1, p1

    const/16 v0, 0xff

    invoke-static {v0, p1}, Ljava/lang/Math;->min(II)I

    move-result p1

    const/4 v0, 0x0

    invoke-static {v0, p1}, Ljava/lang/Math;->max(II)I

    move-result p1

    .line 19
    const v0, 0xffffff

    and-int/2addr p0, v0

    shl-int/lit8 p1, p1, 0x18

    or-int/2addr p0, p1

    return p0
.end method
