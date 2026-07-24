package com.example.snack;

public class StarCalculator {
    // 成人每日推荐摄入量（NRV）基准
    private static final float NRV_CALORIE = 2000f;   // 热量 2000kcal/天
    private static final float NRV_FAT = 60f;         // 脂肪 60g/天
    private static final float NRV_SUGAR = 50f;       // 添加糖 50g/天（WHO推荐）
    private static final float NRV_CARBS = 300f;      // 碳水 300g/天
    private static final float NRV_SODIUM = 2000f;    // 钠 2000mg/天
    private static final float NRV_PROTEIN = 60f;     // 蛋白质 60g/天

    public static int calculateStar(Snack snack) {
        if (snack == null) return 0;

        double score = 5.0;

        // 1. 负面因子：按每100g占每日NRV的比例扣分（权重越高扣得越狠）
        score -= getDeductScore(snack.getCalorie(), NRV_CALORIE, 0.8f);
        score -= getDeductScore(snack.getFat(), NRV_FAT, 0.9f);
        score -= getDeductScore(snack.getSugar(), NRV_SUGAR, 1.2f); // 糖权重最高
        score -= getDeductScore(snack.getCarbs(), NRV_CARBS, 0.4f);
        score -= getDeductScore(snack.getSodium(), NRV_SODIUM, 1.1f); // 钠权重高

        // 2. 正面因子：蛋白质加分，最多加1分
        double proteinBonus = getBonusScore(snack.getProtein(), NRV_PROTEIN, 0.6f);
        score += Math.min(proteinBonus, 1.0);

        // 3. 分值边界限制
        score = Math.max(0, Math.min(5, score));
        // 四舍五入取整星
        return (int) Math.round(score);
    }

    /**
     * 计算扣分数：占比越高扣分越多，线性平滑计算
     */
    private static double getDeductScore(float value, float nrv, float weight) {
        if (value <= 0) return 0;
        // 每占NRV的10%，按权重扣分
        double ratio = value / nrv * 10;
        return ratio * weight * 0.1;
    }

    /**
     * 计算加分数
     */
    private static double getBonusScore(float value, float nrv, float weight) {
        if (value <= 0) return 0;
        double ratio = value / nrv * 10;
        return ratio * weight * 0.1;
    }
}
