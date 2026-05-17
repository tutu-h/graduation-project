package com.lyx.coalaccident.algorithm;  // 定义包路径

import lombok.Data;  // Lombok注解，自动生成getter/setter
import lombok.extern.slf4j.Slf4j;  // Lombok日志注解
import org.springframework.stereotype.Component;  // Spring组件注解

import jakarta.annotation.PostConstruct;  // Spring初始化后执行注解
import java.util.*;  // Java集合框架

/**
 * 基于孤立森林算法的煤矿事故智能预警系统
 *
 * 算法名称：基于孤立森林算法的煤矿多源风险智能预警算法
 * (Coal Mine Multi-Source Risk Intelligent Early Warning Algorithm based on Isolation Forest)
 *
 * 简称：CMIF - Coal Mine Isolation Forest
 *
 * 手动实现孤立森林算法（不依赖外部ML库）
 */
@Slf4j  // 启用Slf4j日志
@Component  // Spring Bean组件
public class IsolationForestAnomalyDetector {

    // ==================== 核心参数配置 ====================
    
    private static final int DEFAULT_NUM_TREES = 100;  // 孤立树的数量，构建100棵树组成森林
    private static final int DEFAULT_SAMPLE_SIZE = 256;  // 每棵树使用的子样本大小，256是经验值
    private static final double DEFAULT_THRESHOLD = 0.55;  // 异常分数阈值，超过此值触发预警

    // ==================== 内部类：孤立树节点 ====================

    /**
     * 孤立树的节点结构
     * 类似于二叉树节点，包含分割信息和左右子节点
     */
    private static class TreeNode {
        boolean isLeaf;  // 是否为叶子节点，true表示是叶子节点
        int splitAttribute;  // 分割使用的特征索引（如第几个监测指标）
        double splitValue;  // 分割值（特征值大于或小于此值决定走哪条分支）
        int size;  // 该节点包含的样本数量
        TreeNode left;  // 左子节点（特征值 < splitValue）
        TreeNode right;  // 右子节点（特征值 >= splitValue）

        /**
         * 构造函数
         * @param isLeaf 是否为叶子节点
         * @param size 节点包含的样本数量
         */
        TreeNode(boolean isLeaf, int size) {
            this.isLeaf = isLeaf;  // 设置是否为叶子节点
            this.size = size;  // 设置样本数量
        }
    }

    // ==================== 内部类：孤立树 ====================

    /**
     * 孤立树（Isolation Tree）
     * 
     * 核心思想：异常点更容易被"孤立"，即从根节点到叶子节点的路径更短
     * 树的构建过程：
     *   1. 随机选择一个特征（监测指标）
     *   2. 在该特征的取值范围内随机选择一个分割值
     *   3. 将数据分为两半，小于分割值的去左子树，大于等于的去右子树
     *   4. 递归重复以上步骤，直到达到最大深度或数据只有一个样本
     */
    private static class IsolationTree {
        private TreeNode root;  // 树的根节点
        private int maxDepth;  // 树的最大深度

        /**
         * 构造函数：构建一棵孤立树
         * @param data 训练数据，每行是一个样本的特征向量
         * @param maxDepth 最大深度限制
         * @param random 随机数生成器（保证可重复性用固定种子）
         */
        IsolationTree(List<double[]> data, int maxDepth, Random random) {
            this.maxDepth = maxDepth;  // 保存最大深度
            this.root = buildTree(data, 0, random);  // 从根节点开始递归构建树
        }

        /**
         * 递归构建孤立树
         * @param data 当前节点需要处理的数据集
         * @param depth 当前递归深度
         * @param random 随机数生成器
         * @return 构建好的树节点
         */
        private TreeNode buildTree(List<double[]> data, int depth, Random random) {
            // 终止条件1：数据为空，直接返回叶子节点
            if (data.isEmpty()) {
                return new TreeNode(true, 0);  // 创建叶子节点，isLeaf=true
            }
            
            // 终止条件2：达到最大深度限制，返回叶子节点
            if (depth >= maxDepth) {
                return new TreeNode(true, data.size());  // 创建叶子节点
            }

            // 获取特征数量（每个样本有多少个监测指标）
            int numAttributes = data.get(0).length;
            
            // 随机选择一个特征进行分割（这是孤立森林的核心随机性）
            int splitAttr = random.nextInt(numAttributes);

            // 获取该特征在所有样本中的值
            double[] values = new double[data.size()];
            for (int i = 0; i < data.size(); i++) {
                values[i] = data.get(i)[splitAttr];  // 提取第splitAttr个特征的值
            }

            // 检查所有值是否相同
            boolean allSame = true;
            for (int i = 1; i < values.length; i++) {
                if (values[i] != values[0]) {  // 如果发现不同的值
                    allSame = false;  // 标记为不是所有值都相同
                    break;
                }
            }
            
            // 如果所有值都相同，无法继续分割，返回叶子节点
            if (allSame) {
                return new TreeNode(true, data.size());
            }

            // 找出该特征值的最小值和最大值
            double min = values[0], max = values[0];  // 初始化最小最大值
            for (double v : values) {
                if (v < min) min = v;  // 更新最小值
                if (v > max) max = v;  // 更新最大值
            }

            double splitValue;  // 分割值
            if (min == max) {
                // 最小值等于最大值，无法分割，返回叶子节点
                return new TreeNode(true, data.size());
            } else {
                // 在[min, max]范围内随机选择分割点
                // 例如：min=5, max=15, 可能在8.3处分割
                splitValue = min + random.nextDouble() * (max - min);
            }

            // 根据分割值将数据分为左右两组
            List<double[]> leftData = new ArrayList<>();  // 左子树数据（小于分割值）
            List<double[]> rightData = new ArrayList<>();  // 右子树数据（大于等于分割值）
            
            for (double[] row : data) {
                if (row[splitAttr] < splitValue) {  // 如果该样本的特征值小于分割值
                    leftData.add(row);  // 加入左子树数据
                } else {
                    rightData.add(row);  // 加入右子树数据
                }
            }

            // 创建当前节点（非叶子节点）
            TreeNode node = new TreeNode(false, data.size());
            node.splitAttribute = splitAttr;  // 记录分割使用的特征
            node.splitValue = splitValue;  // 记录分割值
            node.left = buildTree(leftData, depth + 1, random);  // 递归构建左子树
            node.right = buildTree(rightData, depth + 1, random);  // 递归构建右子树

            return node;  // 返回构建好的节点
        }

        /**
         * 计算一个样本在树中的路径长度
         * 路径长度越短，说明样本越容易被孤立（即越可能是异常）
         * 
         * @param data 要计算的样本特征向量
         * @param node 当前遍历到的节点
         * @param depth 当前深度
         * @return 从根到叶子节点的路径长度
         */
        private int pathLength(double[] data, TreeNode node, int depth) {
            // 如果是叶子节点，返回深度 + 调整因子c()
            // c(n)是一个调整因子，用于平衡不同样本量导致的路径长度差异
            if (node.isLeaf) {
                return (int) (depth + c(node.size));  // 叶子节点的路径长度 = 深度 + 调整因子
            }

            // 根据样本的特征值决定走左子树还是右子树
            if (data[node.splitAttribute] < node.splitValue) {
                // 如果特征值小于分割值，走左子树，深度+1
                return pathLength(data, node.left, depth + 1);
            } else {
                // 如果特征值大于等于分割值，走右子树，深度+1
                return pathLength(data, node.right, depth + 1);
            }
        }

        /**
         * 公开方法：获取一个样本的路径长度（从根节点开始）
         * @param data 样本特征向量
         * @return 路径长度
         */
        public int getPathLength(double[] data) {
            return pathLength(data, root, 0);  // 从根节点(root)，深度0开始计算
        }

        /**
         * 计算叶子节点的调整因子 c(n)
         * 
         * 这是孤立森林的核心公式之一
         * c(n) ≈ 2 * (ln(n-1) + γ) - 2 * (n-1) / n
         * 其中 γ ≈ 0.5772156649 是欧拉-马歇罗尼常数
         * 
         * 作用：标准化不同样本量下的路径长度
         * 使得不同规模的树可以公平比较
         * 
         * @param n 样本数量
         * @return 调整因子
         */
        private double c(int n) {
            if (n <= 1) return 0;  // 边界情况：0或1个样本
            if (n == 2) return 1;  // 边界情况：2个样本
            // 完整的调和平均近似公式
            return 2.0 * (Math.log(n - 1) + 0.5772156649) - (2.0 * (n - 1) / n);
        }
    }

    // ==================== 特征定义 ====================

    // 煤矿监测数据的19个特征（监测指标）
    private static final String[] FEATURE_NAMES = {
        "gasConcentration",      // [0] 瓦斯浓度 - 最重要的指标
        "coConcentration",       // [1] 一氧化碳浓度
        "oxygenConcentration",   // [2] 氧气浓度
        "co2Concentration",      // [3] 二氧化碳浓度
        "h2sConcentration",      // [4] 硫化氢浓度
        "temperature",           // [5] 温度
        "humidity",             // [6] 湿度
        "pressure",             // [7] 压力
        "ventilationRate",      // [8] 通风率
        "windSpeed",            // [9] 风速
        "fanStatus",            // [10] 风机状态 (0=停止, 1=正常, 2=故障)
        "smokeConcentration",   // [11] 烟雾浓度
        "roofDisplacement",     // [12] 顶板离层位移
        "anchorStress",         // [13] 锚杆应力
        "microseismicCount",    // [14] 微震事件次数
        "waterInflow",          // [15] 涌水量
        "shearerTemperature",   // [16] 采煤机温度
        "voltage",             // [17] 电压
        "electricCurrent"      // [18] 电流
    };

    // 每个特征的权重（影响异常分数的程度）
    // 瓦斯、CO、烟雾等危险指标权重更高
    private static final double[] FEATURE_WEIGHTS = {
        1.5,  // gasConcentration - 瓦斯权重最高
        1.4,  // coConcentration - CO权重很高
        1.0,  // oxygenConcentration
        0.8,  // co2Concentration
        1.3,  // h2sConcentration - 硫化氢权重较高
        1.0,  // temperature
        0.5,  // humidity - 湿度权重较低
        0.6,  // pressure
        1.2,  // ventilationRate - 通风率权重较高
        0.7,  // windSpeed
        1.1,  // fanStatus - 风机状态权重较高
        1.3,  // smokeConcentration - 烟雾权重较高
        1.2,  // roofDisplacement - 顶板权重较高
        1.0,  // anchorStress
        0.9,  // microseismicCount
        1.1,  // waterInflow - 涌水量权重较高
        0.8,  // shearerTemperature
        0.6,  // voltage - 电压权重低
        0.7   // electricCurrent
    };

    // ==================== 实例变量 ====================

    private final List<double[]> trainingSamples = new ArrayList<>();  // 存储训练样本的历史数据
    private final List<IsolationTree> forest = new ArrayList<>();  // 孤立森林（100棵树）
    private final Random random = new Random(42);  // 随机数生成器，种子42保证可重复性
    private boolean modelTrained = false;  // 模型是否已训练标志

    /**
     * Spring Bean初始化后执行的方法
     * 打印算法配置信息
     */
    @PostConstruct
    public void init() {
        log.info("========================================");
        log.info("  孤立森林异常检测器初始化完成");
        log.info("  算法: Isolation Forest (手动实现)");
        log.info("  应用: 煤矿多源风险智能预警");
        log.info("  树数量: {}", DEFAULT_NUM_TREES);  // 100棵树
        log.info("  样本大小: {}", DEFAULT_SAMPLE_SIZE);  // 每树256样本
        log.info("  阈值: {}", DEFAULT_THRESHOLD);  // 0.55
        log.info("========================================");
    }

    /**
     * 添加训练样本
     *
     * 这是"增量学习"的核心：
     * 每当有新的监测数据到来时，将其加入训练样本池
     * 系统会自动积累数据，当样本数达到50条时开始训练模型
     *
     * @param data 监测数据对象
     */
    public void addTrainingSample(MonitoringData data) {
        double[] features = extractFeatures(data);  // 从数据对象提取19维特征向量
        if (features != null) {  // 如果特征提取成功
            trainingSamples.add(features);  // 加入训练样本池
            // 如果样本数量超过2000条，移除最早的样本（保持池子不过大）
            if (trainingSamples.size() > 2000) {
                trainingSamples.remove(0);  // FIFO：移除第一个（最早的）
            }
        }
    }

    /**
     * 添加训练样本（从数据库实体转换）
     * 用于从数据库导入的历史数据训练模型
     *
     * @param entity 数据库中的监测数据实体
     */
    public void addTrainingSample(com.lyx.coalaccident.entity.MonitoringData entity) {
        double[] features = extractFeaturesFromEntity(entity);
        if (features != null) {
            trainingSamples.add(features);
            if (trainingSamples.size() > 2000) {
                trainingSamples.remove(0);
            }
        }
    }

    /**
     * 从数据库实体提取19维特征向量
     */
    private double[] extractFeaturesFromEntity(com.lyx.coalaccident.entity.MonitoringData entity) {
        try {
            double[] features = new double[FEATURE_NAMES.length];
            features[0] = nvl(entity.getGasConcentration());
            features[1] = nvl(entity.getCoConcentration());
            features[2] = nvl(entity.getOxygenConcentration());
            features[3] = nvl(entity.getCo2Concentration());
            features[4] = nvl(entity.getH2sConcentration());
            features[5] = nvl(entity.getTemperature());
            features[6] = nvl(entity.getHumidity());
            features[7] = nvl(entity.getPressure());
            features[8] = nvl(entity.getVentilationRate());
            features[9] = nvl(entity.getWindSpeed());
            features[10] = entity.getFanStatus() != null ? entity.getFanStatus().doubleValue() : 1.0;
            features[11] = nvl(entity.getSmokeConcentration());
            features[12] = nvl(entity.getRoofDisplacement());
            features[13] = nvl(entity.getAnchorStress());
            features[14] = entity.getMicroseismicCount() != null ? entity.getMicroseismicCount().doubleValue() : 0.0;
            features[15] = nvl(entity.getWaterInflow());
            features[16] = nvl(entity.getShearerTemperature());
            features[17] = nvl(entity.getVoltage());
            features[18] = nvl(entity.getElectricCurrent());
            return features;
        } catch (Exception e) {
            log.error("从实体提取特征失败: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 从数据库加载数据并训练模型
     *
     * @param dataList 数据库中的监测数据列表
     * @return 训练是否成功
     */
    public boolean trainFromDatabase(java.util.List<com.lyx.coalaccident.entity.MonitoringData> dataList) {
        if (dataList == null || dataList.size() < 50) {
            log.warn("数据库数据不足，需要至少50条，当前: {}", dataList == null ? 0 : dataList.size());
            return false;
        }

        log.info("从数据库加载 {} 条数据进行训练...", dataList.size());

        // 清空旧训练数据，加载新数据
        trainingSamples.clear();
        for (com.lyx.coalaccident.entity.MonitoringData entity : dataList) {
            double[] features = extractFeaturesFromEntity(entity);
            if (features != null) {
                trainingSamples.add(features);
            }
        }

        log.info("成功加载 {} 条训练样本，开始构建孤立森林...", trainingSamples.size());
        return trainModel();
    }

    /**
     * 训练孤立森林模型
     * 
     * 训练过程：
     * 1. 检查样本数量是否足够（至少50条）
     * 2. 计算最大深度（与样本量的对数相关）
     * 3. 构建100棵孤立树
     *    - 每棵树随机抽取256个样本
     *    - 递归分割构建二叉树
     * 4. 保存训练好的森林
     * 
     * @return 训练是否成功
     */
    public boolean trainModel() {
        // 检查样本是否足够
        if (trainingSamples.size() < 50) {
            log.warn("训练样本不足，需要至少 50 条数据，当前仅有 {} 条", trainingSamples.size());
            return false;  // 样本不足，不进行训练
        }

        try {
            log.info("开始训练孤立森林模型，样本数: {}", trainingSamples.size());

            forest.clear();  // 清空旧森林，准备重新训练

            // 计算最大深度：log₂(样本数)，最多不超过20
            // 样本数=256时，log₂(256)=8，所以最大深度=8
            int maxDepth = (int) Math.ceil(Math.log(trainingSamples.size()) / Math.log(2));
            maxDepth = Math.min(maxDepth, 20);  // 最多20层，防止过深

            // 构建100棵孤立树
            for (int i = 0; i < DEFAULT_NUM_TREES; i++) {
                // 随机抽样：从所有样本中随机抽取256个
                List<double[]> sample = new ArrayList<>();  // 存放抽样数据
                int sampleSize = Math.min(DEFAULT_SAMPLE_SIZE, trainingSamples.size());  // 实际抽样数
                List<Integer> indices = new ArrayList<>();  // 所有样本的索引
                
                for (int j = 0; j < trainingSamples.size(); j++) {
                    indices.add(j);  // 添加索引0,1,2,...,n-1
                }
                Collections.shuffle(indices, random);  // 打乱索引顺序（随机抽样）
                
                // 选取前sampleSize个
                for (int j = 0; j < sampleSize; j++) {
                    sample.add(trainingSamples.get(indices.get(j)));
                }

                // 用抽样的数据构建一棵孤立树
                IsolationTree tree = new IsolationTree(sample, maxDepth, new Random(random.nextInt()));
                forest.add(tree);  // 将树加入森林
            }

            modelTrained = true;  // 标记模型已训练
            log.info("孤立森林模型训练完成！树数量: {}", forest.size());
            return true;  // 训练成功

        } catch (Exception e) {
            log.error("模型训练失败: {}", e.getMessage(), e);
            return false;  // 训练失败
        }
    }

    /**
     * 预测异常分数（对外公开的方法）
     * 
     * 综合分数 = 0.7 × 孤立森林分数 + 0.3 × 加权规则分数
     * 
     * @param data 监测数据
     * @return 异常分数（0-1之间，越大越异常）
     */
    public double predictAnomalyScore(MonitoringData data) {
        double[] features = extractFeatures(data);  // 提取特征向量
        if (features == null) return 0.0;  // 提取失败返回0

        // 使用孤立森林计算异常分数
        double ifScore = calculateIsolationForestScore(features);

        // 结合加权规则（辅助参考）
        double ruleScore = calculateWeightedAnomalyScore(features);

        // 综合分数：孤立森林权重70%，加权规则权重30%
        return ifScore * 0.7 + ruleScore * 0.3;
    }

    /**
     * 使用孤立森林算法计算异常分数
     * 
     * 核心公式：
     *   s(x, n) = 2^(-E(h(x))/c(n))
     * 
     * 其中：
     *   - x 是待检测的样本
     *   - n 是样本数量
     *   - h(x) 是样本在树中的路径长度
     *   - E(h(x)) 是样本在所有树中的平均路径长度
     *   - c(n) 是调整因子
     * 
     * 解释：
     *   - 路径越短 → E(h(x))越小 → 分数越接近1 → 越异常
     *   - 路径越长 → E(h(x))越大 → 分数越接近0 → 越正常
     * 
     * @param features 样本的特征向量
     * @return 异常分数
     */
    private double calculateIsolationForestScore(double[] features) {
        // 如果森林为空（模型未训练），使用加权规则
        if (forest.isEmpty()) {
            return calculateWeightedAnomalyScore(features);
        }

        // 计算在所有树中的平均路径长度
        double avgPathLength = 0;  // 累计路径长度
        for (IsolationTree tree : forest) {  // 遍历每一棵树
            avgPathLength += tree.getPathLength(features);  // 加上该样本在这棵树的路径长度
        }
        avgPathLength /= forest.size();  // 求平均

        // 计算异常分数
        double c = c(trainingSamples.size());  // 获取调整因子
        double score = Math.pow(2, -avgPathLength / c);  // s = 2^(-h(x)/c(n))

        return score;  // 返回异常分数
    }

    /**
     * 计算调和平均近似值 c(n)
     * 
     * c(n) ≈ 2 × H(n-1) - 2 × (n-1)/n
     * 其中 H(n) 是调和数，≈ ln(n) + γ
     * 
     * 简化公式：2 × (ln(n-1) + 0.5772) - 2 × (n-1)/n
     * 
     * @param n 样本数量
     * @return 调整因子
     */
    private double c(int n) {
        if (n <= 1) return 0;  // 边界：样本数<=1时，返回0
        if (n == 2) return 1;  // 边界：样本数=2时，返回1
        // 标准公式：2*(ln(n-1) + γ) - 2*(n-1)/n
        return 2.0 * (Math.log(n - 1) + 0.5772156649) - (2.0 * (n - 1) / n);
    }

    /**
     * 加权异常分数计算（规则引擎部分）
     * 
     * 这是辅助计算：
     * 当孤立森林还没训练好时（样本<50），用这个方法作为后备
     * 即使森林训练好后，也用它占30%权重作为补充
     * 
     * 原理：
     *   - 遍历每个特征
     *   - 根据该特征的严重程度和权重计算贡献分
     *   - 最后归一化到0-1范围
     * 
     * @param features 19维特征向量
     * @return 异常分数（0-1）
     */
    private double calculateWeightedAnomalyScore(double[] features) {
        double totalScore = 0.0;  // 累计分数
        double totalWeight = 0.0;  // 累计权重

        // ======== 瓦斯浓度评分 ========
        double gas = features[0];  // 获取瓦斯浓度（第0个特征）
        if (gas >= 1.5) {
            // 瓦斯>=1.5%，满分（最危险）
            totalScore += 1.0 * FEATURE_WEIGHTS[0];
        } else if (gas >= 1.0) {
            // 瓦斯>=1.0%，70%分数
            totalScore += 0.7 * FEATURE_WEIGHTS[0];
        } else if (gas >= 0.5) {
            // 瓦斯>=0.5%，30%分数
            totalScore += 0.3 * FEATURE_WEIGHTS[0];
        }

        // ======== 一氧化碳(CO)浓度评分 ========
        double co = features[1];  // 获取CO浓度
        if (co >= 50) {
            // CO>=50ppm，满分
            totalScore += 1.0 * FEATURE_WEIGHTS[1];
        } else if (co >= 25) {
            // CO>=25ppm，60%分数
            totalScore += 0.6 * FEATURE_WEIGHTS[1];
        } else if (co >= 10) {
            // CO>=10ppm，20%分数
            totalScore += 0.2 * FEATURE_WEIGHTS[1];
        }

        // ======== 氧气浓度评分 ========
        // 注意：氧气是越低越危险
        double oxygen = features[2];
        if (oxygen <= 14) {
            // 氧气<=14%，满分
            totalScore += 1.0 * FEATURE_WEIGHTS[2];
        } else if (oxygen <= 16) {
            // 氧气<=16%，60%分数
            totalScore += 0.6 * FEATURE_WEIGHTS[2];
        }

        // ======== 温度评分 ========
        double temp = features[5];
        if (temp >= 45) {
            // 温度>=45°C，满分
            totalScore += 1.0 * FEATURE_WEIGHTS[5];
        } else if (temp >= 38) {
            // 温度>=38°C，50%分数
            totalScore += 0.5 * FEATURE_WEIGHTS[5];
        }

        // ======== 通风率评分 ========
        // 注意：通风率是越低越危险
        double vent = features[8];
        if (vent < 2) {
            // 通风率<2，满分
            totalScore += 1.0 * FEATURE_WEIGHTS[8];
        } else if (vent < 4) {
            // 通风率<4，70%分数
            totalScore += 0.7 * FEATURE_WEIGHTS[8];
        } else if (vent < 6) {
            // 通风率<6，30%分数
            totalScore += 0.3 * FEATURE_WEIGHTS[8];
        }

        // ======== 风机状态评分 ========
        // 0=停止, 1=正常, 2=故障
        if (features[10] == 2) {
            // 风机故障，满分
            totalScore += 1.0 * FEATURE_WEIGHTS[10];
        } else if (features[10] == 0) {
            // 风机停止，50%分数
            totalScore += 0.5 * FEATURE_WEIGHTS[10];
        }

        // ======== 烟雾浓度评分 ========
        double smoke = features[11];
        if (smoke >= 50) {
            // 烟雾>=50，满分
            totalScore += 1.0 * FEATURE_WEIGHTS[11];
        } else if (smoke >= 30) {
            // 烟雾>=30，60%分数
            totalScore += 0.6 * FEATURE_WEIGHTS[11];
        }

        // ======== 顶板离层评分 ========
        double roof = features[12];
        if (roof >= 50) {
            // 顶板位移>=50mm，满分
            totalScore += 1.0 * FEATURE_WEIGHTS[12];
        } else if (roof >= 30) {
            // 顶板位移>=30mm，50%分数
            totalScore += 0.5 * FEATURE_WEIGHTS[12];
        }

        // ======== 涌水量评分 ========
        double water = features[15];
        if (water >= 500) {
            // 涌水量>=500m³/h，满分
            totalScore += 1.0 * FEATURE_WEIGHTS[15];
        } else if (water >= 300) {
            // 涌水量>=300m³/h，50%分数
            totalScore += 0.5 * FEATURE_WEIGHTS[15];
        }

        // 累加所有权重
        for (double w : FEATURE_WEIGHTS) {
            totalWeight += w;
        }

        // 归一化到0-1范围，并放大1.5倍以提高灵敏度
        return Math.min(totalScore / totalWeight * 1.5, 1.0);
    }

    /**
     * 主分析入口（对外公开的方法）
     * 
     * 完整分析流程：
     * 1. 计算孤立森林异常分数
     * 2. 应用规则引擎检测
     * 3. 计算综合风险等级
     * 4. 生成预警建议
     * 5. 分析趋势
     * 6. 判断是否需要预警
     * 7. 增量学习（将当前数据加入训练集）
     * 8. 自动训练模型
     * 
     * @param data 监测数据
     * @return 完整的异常分析结果
     */
    public AnomalyResult analyze(MonitoringData data) {
        AnomalyResult result = new AnomalyResult();  // 创建结果对象
        result.setTimestamp(new Date());  // 设置分析时间
        result.setCoalMineId(data.getCoalMineId());  // 设置煤矿ID

        // 步骤1：计算孤立森林异常分数
        double anomalyScore = predictAnomalyScore(data);
        result.setAnomalyScore(anomalyScore);  // 保存分数

        // 步骤2：规则引擎检测（硬性阈值告警）
        List<String> ruleAlerts = applyRuleEngine(data);
        result.setRuleAlerts(ruleAlerts);  // 保存告警列表

        // 步骤3：计算综合风险等级（1-5级）
        int riskLevel = calculateRiskLevel(anomalyScore, ruleAlerts);
        result.setRiskLevel(riskLevel);  // 保存风险等级

        // 步骤3.5：计算综合风险指数(0-100) - 前端显示用
        int currentRiskLevel = calculateCurrentRiskLevel(anomalyScore, ruleAlerts);
        result.setCurrentRiskLevel(currentRiskLevel);

        // 步骤4：生成预警建议
        result.setSuggestions(generateSuggestions(data, anomalyScore, ruleAlerts));

        // 步骤5：趋势分析
        String trend = analyzeTrend(data);
        result.setTrendPrediction(trend);

        // 步骤6：判断是否需要预警
        boolean shouldAlert = anomalyScore > DEFAULT_THRESHOLD ||  // 异常分数超过阈值
                               !ruleAlerts.isEmpty() ||  // 或者有规则告警
                               riskLevel >= 3;  // 或者风险等级>=3
        result.setShouldAlert(shouldAlert);  // 保存预警标志

        // 步骤7：增量学习 - 将当前数据加入训练样本池
        addTrainingSample(data);

        // 步骤8：如果模型未训练且样本足够，自动训练
        if (!modelTrained && trainingSamples.size() >= 50) {
            trainModel();  // 开始训练
        }

        return result;  // 返回分析结果
    }

    /**
     * 从监测数据对象提取19维特征向量
     * 
     * 数据预处理：将数据库中的MonitoringData对象转换为算法需要的double数组
     * 
     * @param data 原始监测数据对象
     * @return 19维特征向量
     */
    private double[] extractFeatures(MonitoringData data) {
        try {
            double[] features = new double[FEATURE_NAMES.length];  // 创建19维数组
            features[0] = nvl(data.getGasConcentration());  // 瓦斯浓度
            features[1] = nvl(data.getCoConcentration());  // CO浓度
            features[2] = nvl(data.getOxygenConcentration());  // 氧气浓度
            features[3] = nvl(data.getCo2Concentration());  // CO2浓度
            features[4] = nvl(data.getH2sConcentration());  // H2S浓度
            features[5] = nvl(data.getTemperature());  // 温度
            features[6] = nvl(data.getHumidity());  // 湿度
            features[7] = nvl(data.getPressure());  // 压力
            features[8] = nvl(data.getVentilationRate());  // 通风率
            features[9] = nvl(data.getWindSpeed());  // 风速
            features[10] = nvl(data.getFanStatus() != null ? (double) data.getFanStatus() : null);  // 风机状态
            features[11] = nvl(data.getSmokeConcentration());  // 烟雾浓度
            features[12] = nvl(data.getRoofDisplacement());  // 顶板离层
            features[13] = nvl(data.getAnchorStress());  // 锚杆应力
            features[14] = nvl(data.getMicroseismicCount() != null ? (double) data.getMicroseismicCount() : null);  // 微震次数
            features[15] = nvl(data.getWaterInflow());  // 涌水量
            features[16] = nvl(data.getShearerTemperature());  // 采煤机温度
            features[17] = nvl(data.getVoltage());  // 电压
            features[18] = nvl(data.getElectricCurrent());  // 电流
            return features;  // 返回特征向量
        } catch (Exception e) {
            log.error("特征提取失败: {}", e.getMessage());  // 记录错误
            return null;  // 提取失败返回null
        }
    }

    /**
     * 空值处理函数
     * 如果值为null，返回0.0；否则返回原值
     * 
     * @param val 可能为null的Double值
     * @return 如果为null返回0.0，否则返回原值
     */
    private double nvl(Double val) {
        return val != null ? val : 0.0;  // 三元运算符：条件 ? 值1 : 值2
    }

    /**
     * 规则引擎检测
     * 
     * 与加权规则不同，这里是"硬性阈值"：
     * - 只要超过阈值，立即产生告警
     * - 不考虑权重，直接输出告警信息
     * 
     * 这些阈值是国家安监标准的硬性规定
     * 
     * @param data 监测数据
     * @return 告警信息列表
     */
    private List<String> applyRuleEngine(MonitoringData data) {
        List<String> alerts = new ArrayList<>();  // 告警列表

        // 瓦斯告警（最重要）
        if (data.getGasConcentration() != null && data.getGasConcentration() >= 1.5) {
            // 瓦斯>=1.5%，存在爆炸风险，立即告警
            alerts.add("瓦斯浓度超过1.5%，存在爆炸风险");
        } else if (data.getGasConcentration() != null && data.getGasConcentration() >= 1.0) {
            // 瓦斯>=1.0%，需加强通风
            alerts.add("瓦斯浓度超过1.0%，需加强通风");
        }

        // 一氧化碳告警
        if (data.getCoConcentration() != null && data.getCoConcentration() >= 50) {
            // CO>=50ppm，存在中毒风险
            alerts.add("一氧化碳浓度超过50ppm，存在中毒风险");
        }

        // 氧气告警（低氧）
        if (data.getOxygenConcentration() != null && data.getOxygenConcentration() <= 14) {
            // O2<=14%，存在窒息风险
            alerts.add("氧气浓度低于14%，存在窒息风险");
        }

        // 温度告警
        if (data.getTemperature() != null && data.getTemperature() >= 50) {
            // 温度>=50°C，存在热射病风险
            alerts.add("温度超过50°C，存在热射病风险");
        }

        // 通风率告警
        if (data.getVentilationRate() != null && data.getVentilationRate() < 2) {
            // 通风率<2，严重不足
            alerts.add("通风率严重不足");
        }

        // 风机状态告警
        if (data.getFanStatus() != null && data.getFanStatus() == 2) {
            // 风机故障
            alerts.add("风机故障，需立即检修");
        }

        // 烟雾告警（火灾指标）
        if (data.getSmokeConcentration() != null && data.getSmokeConcentration() >= 50) {
            // 烟雾>=50，可能存在火灾
            alerts.add("检测到烟雾，可能存在火灾");
        }

        // 顶板告警
        if (data.getRoofDisplacement() != null && data.getRoofDisplacement() >= 50) {
            // 顶板位移>=50mm，存在坍塌风险
            alerts.add("顶板位移超限，存在坍塌风险");
        }

        return alerts;  // 返回所有告警
    }

    /**
     * 计算综合风险等级
     *
     * 等级划分：
     * - 5级（红色）：异常分数>=0.8，极度危险
     * - 4级（橙色）：异常分数>=0.65，高度危险
     * - 3级（黄色）：异常分数>=0.5，中度危险
     * - 2级（蓝色）：异常分数>=0.35，轻度异常
     * - 1级（绿色）：正常
     *
     * 注意：即使异常分数不高，如果有规则告警也会提升等级
     *
     * @param anomalyScore 孤立森林计算的异常分数
     * @param ruleAlerts 规则引擎产生的告警列表
     * @return 风险等级 1-5
     */
    private int calculateRiskLevel(double anomalyScore, List<String> ruleAlerts) {
        if (anomalyScore >= 0.8) return 5;  // 红色预警：极度危险
        if (anomalyScore >= 0.65) return 4;  // 橙色预警：高度危险
        if (anomalyScore >= 0.5) return 3;  // 黄色预警：中度危险
        if (anomalyScore >= 0.35) return 2;  // 蓝色预警：轻度异常

        // 如果有规则告警，至少3级（中度）
        if (!ruleAlerts.isEmpty()) {
            // 规则告警越多，等级越高，最少3级
            return Math.max(3, ruleAlerts.size() + 1);
        }

        return 1;  // 正常
    }

    /**
     * 计算综合风险指数(0-100)
     * 
     * 将异常分数(0-1)转换为前端显示的风险指数(0-100)
     * 同时考虑规则告警的数量来提高风险指数
     * 
     * @param anomalyScore 异常分数(0-1)
     * @param ruleAlerts 规则告警列表
     * @return 风险指数(0-100)
     */
    private int calculateCurrentRiskLevel(double anomalyScore, List<String> ruleAlerts) {
        // 基础分数：异常分数 * 100
        int baseScore = (int) (anomalyScore * 100);
        
        // 规则告警加分：每个告警+10分
        int alertBonus = ruleAlerts.size() * 10;
        
        // 计算综合分数
        int score = baseScore + alertBonus;
        
        // 确保在0-100范围内
        return Math.min(100, Math.max(0, score));
    }

    /**
     * 生成预警建议
     * 
     * 根据异常分数和具体指标生成针对性的建议
     * 分为三个层次：
     * 1. 紧急情况：立即撤离、启动预案
     * 2. 关注情况：针对具体指标给出建议
     * 3. 正常情况：常规监测
     * 
     * @param data 监测数据
     * @param anomalyScore 异常分数
     * @param ruleAlerts 规则告警列表
     * @return 建议列表
     */
    private List<String> generateSuggestions(MonitoringData data, double anomalyScore, List<String> ruleAlerts) {
        List<String> suggestions = new ArrayList<>();  // 建议列表

        // 紧急情况：异常分数很高或告警很多
        if (anomalyScore >= 0.8 || ruleAlerts.size() >= 3) {
            suggestions.add("立即启动应急预案");  // 最高优先级
            suggestions.add("通知所有井下人员紧急撤离");
            suggestions.add("报告矿山安全管理部门");
            return suggestions;  // 直接返回，不继续检查
        }

        // 气体相关建议
        if (data.getGasConcentration() != null && data.getGasConcentration() >= 0.8) {
            suggestions.add("加强通风，降低瓦斯浓度");
        }

        if (data.getCoConcentration() != null && data.getCoConcentration() >= 20) {
            suggestions.add("检查是否存在燃烧或泄漏");
        }

        if (data.getOxygenConcentration() != null && data.getOxygenConcentration() <= 17) {
            suggestions.add("加强通风，提高氧气浓度");
        }

        // 环境建议
        if (data.getTemperature() != null && data.getTemperature() >= 35) {
            suggestions.add("检查降温设备运行状态");
        }

        // 通风建议
        if (data.getVentilationRate() != null && data.getVentilationRate() < 6) {
            suggestions.add("增加通风量");
        }

        if (data.getFanStatus() != null && data.getFanStatus() != 1) {
            suggestions.add("检查风机运行状态");
        }

        // 火灾建议
        if (data.getSmokeConcentration() != null && data.getSmokeConcentration() >= 30) {
            suggestions.add("排查火灾隐患");
        }

        // 顶板建议
        if (data.getRoofDisplacement() != null && data.getRoofDisplacement() >= 30) {
            suggestions.add("加强顶板支护");
        }

        // 如果没有具体建议，添加通用建议
        if (suggestions.isEmpty()) {
            suggestions.add("系统运行正常，继续常规监测");
        } else {
            suggestions.add("增加巡检频次");  // 通用建议
        }

        return suggestions;  // 返回建议列表
    }

    /**
     * 趋势分析
     * 
     * 基于最近5条数据，分析瓦斯和温度的变化趋势
     * 
     * 趋势判断：
     * - 快速上升：瓦斯和温度都在上升
     * - 上升：至少有一个在上升
     * - 下降：至少有一个在明显下降
     * - 平稳：没有明显变化
     * 
     * @param data 监测数据（最新一条）
     * @return 趋势描述
     */
    private String analyzeTrend(MonitoringData data) {
        // 数据不足5条，无法分析趋势
        if (trainingSamples.size() < 5) {
            return "数据不足";  // 返回提示
        }

        // 取最近5条数据
        int start = Math.max(0, trainingSamples.size() - 5);  // 开始索引
        List<double[]> recent = trainingSamples.subList(start, trainingSamples.size());  // 最近5条

        // 计算瓦斯变化趋势
        double gasTrend = 0;  // 瓦斯变化率
        for (int i = 1; i < recent.size(); i++) {
            // 每相邻两条的变化量累加
            gasTrend += recent.get(i)[0] - recent.get(i - 1)[0];
        }
        gasTrend /= (recent.size() - 1);  // 求平均变化率

        // 计算温度变化趋势
        double tempTrend = 0;  // 温度变化率
        for (int i = 1; i < recent.size(); i++) {
            tempTrend += recent.get(i)[5] - recent.get(i - 1)[5];
        }
        tempTrend /= (recent.size() - 1);  // 求平均变化率

        // 统计上升的指标数量
        int riseCount = 0;
        if (gasTrend > 0.05) riseCount++;  // 瓦斯上升
        if (tempTrend > 0.5) riseCount++;  // 温度上升

        // 判断趋势
        if (riseCount >= 2) return "快速上升";  // 两个都在升
        if (riseCount >= 1) return "上升";  // 至少一个在升
        if (gasTrend < -0.05 || tempTrend < -0.5) return "下降";  // 任一下降
        return "平稳";  // 没有明显变化
    }

    /**
     * 获取模型训练状态
     * @return true=已训练，false=未训练
     */
    public boolean isModelTrained() {
        return modelTrained;
    }

    /**
     * 获取当前训练样本数量
     * @return 样本数量
     */
    public int getTrainingSampleCount() {
        return trainingSamples.size();
    }

    // ==================== 内部类：数据结构 ====================

    /**
     * 监测数据对象（内部类）
     * 
     * 对应数据库中的监测数据表
     * 包含19个监测指标
     */
    @Data  // Lombok：自动生成getter/setter
    public static class MonitoringData {
        private Long coalMineId;  // 煤矿ID
        private Double gasConcentration;  // 瓦斯浓度(%)
        private Double coConcentration;  // CO浓度(ppm)
        private Double oxygenConcentration;  // 氧气浓度(%)
        private Double co2Concentration;  // CO2浓度(%)
        private Double h2sConcentration;  // 硫化氢浓度(ppm)
        private Double temperature;  // 温度(°C)
        private Double humidity;  // 湿度(%)
        private Double pressure;  // 压力(MPa)
        private Double ventilationRate;  // 通风率(m³/min)
        private Double windSpeed;  // 风速(m/s)
        private Integer fanStatus;  // 风机状态(0=停止,1=正常,2=故障)
        private Double smokeConcentration;  // 烟雾浓度(%)
        private Double roofDisplacement;  // 顶板离层(mm)
        private Double anchorStress;  // 锚杆应力(MPa)
        private Integer microseismicCount;  // 微震事件次数
        private Double waterInflow;  // 涌水量(m³/h)
        private Double shearerTemperature;  // 采煤机温度(°C)
        private Double voltage;  // 电压(V)
        private Double electricCurrent;  // 电流(A)
    }

    /**
     * 异常检测结果对象（内部类）
     * 
     * 包含完整的分析结果：
     * - currentRiskLevel: 综合风险指数(0-100) - 前端显示用
     * - anomalyScore: 异常分数(0-1)
     * - riskLevel: 风险等级(1-5)
     * - 告警列表
     * - 预警建议
     * - 趋势预测
     * - 是否需要预警
     */
    @Data  // Lombok：自动生成getter/setter
    public static class AnomalyResult {
        private Date timestamp;  // 分析时间
        private Long coalMineId;  // 煤矿ID
        private double anomalyScore;  // 异常分数(0-1)
        private int currentRiskLevel;  // 综合风险指数(0-100)，前端显示用
        private List<String> ruleAlerts;  // 规则告警列表
        private int riskLevel;  // 风险等级(1-5)
        private List<String> suggestions;  // 预警建议
        private String trendPrediction;  // 趋势预测
        private boolean shouldAlert;  // 是否需要预警
    }
}
