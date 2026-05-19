from docx import Document
from docx.enum.text import WD_ALIGN_PARAGRAPH, WD_BREAK
from docx.oxml.ns import qn
from docx.shared import Cm, Pt


OUTPUT_PATH = r"D:\资料\毕设\附录Ⅰ-Isolation Forest英文原文与中文翻译.docx"


CITATION = (
    "英文原文节选自：Liu, F. T., Ting, K. M., & Zhou, Z.-H. "
    "Isolation Forest. 2008 Eighth IEEE International Conference on Data Mining "
    "(ICDM), Pisa, Italy, 2008: 413-422. DOI: 10.1109/ICDM.2008.17。"
)

NOTE = "说明：为满足毕业论文附录篇幅要求，以下内容节选自原论文主体部分，并提供对应中文翻译。"


EN_TITLE = "Isolation Forest"
EN_SUBTITLE = "English Original (Excerpt)"
CN_SUBTITLE = "中文翻译"


EN_SECTIONS = [
    (
        "Title and Source Information",
        [
            "Paper Title: Isolation Forest",
            "Authors: Fei Tony Liu, Kai Ming Ting, Zhi-Hua Zhou",
            "Source: Proceedings of the 2008 Eighth IEEE International Conference on Data Mining (ICDM)",
            "Pages: 413-422",
            "DOI: 10.1109/ICDM.2008.17",
        ],
    ),
    (
        "Abstract",
        [
            "Most existing model-based approaches to anomaly detection construct a profile of normal instances, then identify instances that do not conform to the normal profile as anomalies. This paper proposes a fundamentally different model-based method that explicitly isolates anomalies instead of profiling normal points. To our best knowledge, the concept of isolation has not been explored in current literature. The use of isolation enables the proposed method, iForest, to exploit sub-sampling to an extent that is not feasible in existing methods, creating an algorithm which has a linear time complexity with a low constant and a low memory requirement. Our empirical evaluation shows that iForest performs favourably to ORCA, a near-linear time complexity distance-based method, LOF and Random Forests in terms of AUC and processing time, and especially in large data sets. iForest also works well in high dimensional problems which have a large number of irrelevant attributes, and in situations where training set does not contain any anomalies.",
        ],
    ),
    (
        "1 Introduction",
        [
            "Anomalies are data patterns that have different data characteristics from normal instances. The detection of anomalies has significant relevance and often provides critical actionable information in various application domains. For example, anomalies in credit card transactions could signify fraudulent use of credit cards. An anomalous spot in an astronomy image could indicate the discovery of a new star. An unusual computer network traffic pattern could stand for an unauthorised access. These applications demand anomaly detection algorithms with high detection performance and fast execution.",
            "Most existing model-based approaches to anomaly detection construct a profile of normal instances, then identify instances that do not conform to the normal profile as anomalies. Notable examples such as statistical methods, classification-based methods, and clustering-based methods all use this general approach. Two major drawbacks of this approach are: first, the anomaly detector is optimized to profile normal instances, but not optimized to detect anomalies. As a consequence, the results of anomaly detection might not be as good as expected, causing too many false alarms or too few anomalies being detected. Second, many existing methods are constrained to low dimensional data and small data size because of their high computational complexity.",
            "This paper proposes a different type of model-based method that explicitly isolates anomalies rather than profiles normal instances. To achieve this, the proposed method takes advantage of two anomalies' quantitative properties: they are the minority consisting of fewer instances, and they have attribute values that are very different from those of normal instances. In other words, anomalies are few and different, which makes them more susceptible to isolation than normal points. A tree structure can be constructed effectively to isolate every single instance. Because of their susceptibility to isolation, anomalies are expected to be isolated closer to the root of the tree; this is the basic intuition behind the proposed method.",
            "The proposed method differs from statistical, classification-based, clustering-based, distance-based and density-based anomaly detectors in the following ways. First, the isolation characteristic of iTrees enables them to build partial models and exploit sub-sampling to an extent that is not feasible in existing methods. Since a large part of an iTree that isolates normal points is not needed for anomaly detection, it does not need to be constructed. A small sample size produces better iTrees because the swamping and masking effects are reduced. Second, iForest utilizes no distance or density measures to detect anomalies. This eliminates the major computational cost of distance calculation in distance-based and density-based methods. Third, iForest has a linear time complexity with a low constant and a low memory requirement. Fourth, iForest has the capacity to scale up to handle extremely large data size and high-dimensional problems with a large number of irrelevant attributes.",
            "The paper is organized as follows. Section 2 demonstrates isolation at work using an iTree that recursively partitions data, and a new anomaly score based on iTrees is proposed. Section 3 describes the characteristic of this method that helps to tackle the problems of swamping and masking. Section 4 provides the algorithms to construct iTrees and iForest. Section 5 empirically compares this method with three state-of-the-art anomaly detectors; the paper also analyses the efficiency of the proposed method and reports the experimental results in terms of AUC and processing time. Section 6 provides a discussion on efficiency, and Section 7 concludes the paper.",
        ],
    ),
    (
        "2 Isolation and Isolation Trees",
        [
            "In this paper, the term isolation means separating an instance from the rest of the instances. Since anomalies are few and different, they are more susceptible to isolation. In a data-induced random tree, partitioning of instances is repeated recursively until all instances are isolated. This random partitioning produces noticeably shorter paths for anomalies since the fewer instances of anomalies result in a smaller number of partitions and instances with distinguishable attribute values are more likely to be separated in early partitioning. Hence, when a forest of random trees collectively produces shorter path lengths for some particular points, then they are highly likely to be anomalies.",
            "To demonstrate the idea that anomalies are more susceptible to isolation under random partitioning, the paper illustrates an example to visualize the random partitioning of a normal point versus an anomaly. A normal point generally requires more partitions to be isolated. The opposite is also true for the anomaly point, which generally requires fewer partitions to be isolated. In the example, partitions are generated by randomly selecting an attribute and then randomly selecting a split value between the maximum and minimum values of the selected attribute. Since recursive partitioning can be represented by a tree structure, the number of partitions required to isolate a point is equivalent to the path length from the root node to a terminating node. Therefore, the path length of a normal point is greater than the path length of an anomaly point.",
            "Since each partition is randomly generated, individual trees are generated with different sets of partitions. The method averages path lengths over a number of trees to find the expected path length. The paper shows that the average path lengths of anomaly points and normal points converge when the number of trees increases. It further shows that anomalies have path lengths shorter than normal instances, which is the direct basis for anomaly scoring in iForest.",
            "Definition: Isolation Tree. Let T be a node of an isolation tree. T is either an external node with no child, or an internal node with one test and exactly two daughter nodes. A test consists of an attribute q and a split value p such that the test q < p divides data points into Tl and Tr. Given a sample of data X = {x1, ..., xn} of n instances from a d-variate distribution, to build an isolation tree, the method recursively divides X by randomly selecting an attribute q and a split value p until either the tree reaches a height limit, the sample size becomes one, or all data in X have the same values.",
            "An iTree is a proper binary tree, where each node in the tree has exactly zero or two daughter nodes. Assuming all instances are distinct, each instance is isolated to an external node when an iTree is fully grown. In this case, the number of external nodes is n, the number of internal nodes is n - 1, and the total number of nodes is 2n - 1. Thus, the memory requirement is bounded and only grows linearly with n.",
            "The task of anomaly detection is to provide a ranking that reflects the degree of anomaly. One way to detect anomalies is to sort data points according to their path lengths or anomaly scores; anomalies are the points that are ranked at the top of the list. The path length h(x) of a point x is measured by the number of edges x traverses in an iTree from the root node until the traversal is terminated at an external node.",
            "An anomaly score is required for any anomaly detection method. The difficulty in deriving such a score from h(x) is that while the maximum possible height of an iTree grows in the order of n, the average height grows in the order of log n. Since iTrees have an equivalent structure to Binary Search Trees in terms of external node termination and unsuccessful search, the paper borrows the analysis from Binary Search Trees to estimate the average path length of iTrees. This average path length is then used for normalization so that anomaly scores can be compared meaningfully across different settings.",
        ],
    ),
    (
        "3 Characteristic of Isolation Trees",
        [
            "This section describes the characteristic of iTrees and their unique way of handling the effects of swamping and masking. As a tree ensemble that employs isolation trees, iForest identifies anomalies as points having shorter path lengths, and it has multiple trees acting as experts to target different anomalies. Since iForest does not need to isolate all normal instances, that is, the majority of the training sample, iForest is able to work well with a partial model without isolating all normal points and therefore builds models using a small sample size.",
            "Contrary to existing methods where large sampling size is more desirable, the isolation method works best when the sampling size is kept small. Large sampling size reduces iForest's ability to isolate anomalies because normal instances can interfere with the isolation process and therefore reduce its ability to clearly isolate anomalies. Thus, sub-sampling provides a favourable environment for iForest to work well. Throughout the paper, sub-sampling is conducted by random selection of instances without replacement.",
            "Problems of swamping and masking have been studied extensively in anomaly detection. Swamping refers to wrongly identifying normal instances as anomalies. When normal instances are too close to anomalies, the number of partitions required to separate anomalies increases, which makes it harder to distinguish anomalies from normal instances. Masking is the existence of too many anomalies concealing their own presence. When an anomaly cluster is large and dense, it also increases the number of partitions to isolate each anomaly. Under these circumstances, evaluations using these trees have longer path lengths, making anomalies more difficult to detect. The paper emphasizes that both swamping and masking are a result of too many data for the purpose of anomaly detection. The unique characteristic of isolation trees allows iForest to build a partial model by sub-sampling, which incidentally alleviates the effects of swamping and masking.",
        ],
    ),
    (
        "4 Anomaly Detection using iForest",
        [
            "Anomaly detection using iForest is a two-stage process. The first, training stage, builds isolation trees using sub-samples of the training set. The second, testing stage, passes the test instances through isolation trees to obtain an anomaly score for each instance.",
        ],
    ),
    (
        "4.1 Training Stage",
        [
            "In the training stage, iTrees are constructed by recursively partitioning the given training set until instances are isolated or a specific tree height is reached, which results in a partial model. The tree height limit l is automatically set by the sub-sampling size psi, where l = ceiling(log2 psi), which is approximately the average tree height. The rationale of growing trees up to the average tree height is that the method is only interested in data points that have shorter-than-average path lengths, as those points are more likely to be anomalies.",
            "Algorithm 1: iForest(X, t, psi)\nInputs: X - input data, t - number of trees, psi - sub-sampling size\nOutput: a set of t iTrees\n1. Initialize Forest.\n2. Set height limit l = ceiling(log2 psi).\n3. For i = 1 to t do:\n4.     X' <- sample(X, psi)\n5.     Forest <- Forest U iTree(X', 0, l)\n6. End for.\n7. Return Forest.",
            "There are two input parameters to the iForest algorithm: the sub-sampling size psi and the number of trees t. The paper points out that when psi increases to a desired value, iForest detects reliably and there is no need to increase psi further, because doing so increases processing time and memory size without any gain in detection performance. Empirically, the authors find that setting psi to 128 or 256 generally provides enough details to perform anomaly detection across a wide range of data. Unless otherwise specified, the paper uses psi = 256 as the default value for experiments.",
            "The number of trees t controls the ensemble size. The paper finds that path lengths usually converge well before t = 100. Unless otherwise specified, the experiments use t = 100 as the default value. At the end of the training process, a collection of trees is returned and is ready for the evaluation stage. The complexity of training an iForest is O(t psi log psi).",
        ],
    ),
    (
        "4.2 Evaluating Stage",
        [
            "In the evaluating stage, an anomaly score s is derived from the expected path length E(h(x)) for each test instance. The expected path length is derived by passing instances through each iTree in an iForest. Using the PathLength function, a single path length h(x) is derived by counting the number of edges from the root node to a terminating node as instance x traverses through an iTree. When x is terminated at an external node where Size > 1, the return value is e plus an adjustment c(Size). The adjustment accounts for an unbuilt subtree beyond the tree height limit. When h(x) is obtained for each tree of the ensemble, an anomaly score is produced by computing s(x, psi). To find the top m anomalies, one simply sorts the data using s in descending order. The first m instances are the top m anomalies.",
            "Algorithm 3: PathLength(x, T, e)\nInputs: x - an instance, T - an iTree, e - current path length; to be initialized to zero when first called\nOutput: path length of x\n1. If T is an external node, return e + c(T.size).\n2. Let a <- T.splitAtt.\n3. If x_a < T.splitValue, return PathLength(x, T.left, e + 1).\n4. Else return PathLength(x, T.right, e + 1).",
        ],
    ),
    (
        "5 Empirical Evaluation",
        [
            "The paper presents four sets of experiments designed to evaluate iForest. In the first experiment, iForest is compared with ORCA, LOF and Random Forests. In the second experiment, the impact of different sub-sampling sizes is examined using the two largest data sets in the experiments. In the third experiment, iForest is extended to handle high-dimensional data by reducing attribute space before tree construction through a simple univariate test for each sub-sample. In the fourth experiment, the paper studies situations where anomaly labels are unavailable in the training stage and examines whether the method still performs effectively. These experiments are used to demonstrate both the detection capability and the computational efficiency of iForest.",
        ],
    ),
]


CN_SECTIONS = [
    (
        "题名与来源信息",
        [
            "论文题名：Isolation Forest",
            "作者：Fei Tony Liu，Kai Ming Ting，Zhi-Hua Zhou",
            "来源：2008 Eighth IEEE International Conference on Data Mining (ICDM)",
            "页码：413-422",
            "DOI：10.1109/ICDM.2008.17",
        ],
    ),
    (
        "摘要",
        [
            "现有大多数基于模型的异常检测方法，都是先构建正常样本的轮廓，再把不符合该正常轮廓的样本识别为异常。本文提出了一种根本不同的基于模型的方法，它不是去刻画正常点，而是直接对异常进行显式隔离。据作者所知，当前文献中尚未对“隔离”这一思想进行系统探索。隔离思想的引入，使得所提出的方法 iForest 能够在现有方法难以实现的程度上利用子采样，从而形成一种具有线性时间复杂度、常数项较低且内存需求较小的算法。实证评估结果表明，在 AUC 和处理时间方面，iForest 相比近似线性时间的距离型方法 ORCA、LOF 以及随机森林都具有较好的表现，尤其是在大规模数据集上更为明显。iForest 在高维问题、包含大量无关属性的问题以及训练集中不含异常样本的情形下，同样能够取得良好效果。",
        ],
    ),
    (
        "1 引言",
        [
            "异常是指那些在数据特征上明显不同于正常样本的数据模式。异常检测具有重要现实意义，并且常常能够在多种应用领域中提供关键且可操作的信息。例如，信用卡交易中的异常可能意味着信用卡被欺诈使用；天文学图像中的异常亮点可能意味着新恒星的发现；异常的计算机网络流量模式则可能代表未授权访问。这些应用都要求异常检测算法同时具备较高的检测性能和较快的执行速度。",
            "现有大多数基于模型的异常检测方法，通常先建立正常样本的轮廓，再将不符合该轮廓的样本判为异常。统计方法、基于分类的方法以及基于聚类的方法，基本都遵循这一思路。但这种思路存在两个主要缺点：其一，异常检测器的优化目标是刻画正常样本，而不是直接针对异常进行优化，因此最终结果可能不够理想，既可能导致误报过多，也可能导致漏检较多；其二，许多现有方法由于计算复杂度较高，通常只能应用于低维、小规模数据场景。",
            "本文提出了一种不同类型的基于模型的异常检测方法，即不再去刻画正常样本，而是直接隔离异常样本。为实现这一点，所提出的方法利用了异常的两个定量特征：第一，异常通常只占少数；第二，异常的属性取值往往与正常样本有明显差异。换句话说，异常具有“少且不同”的特性，因此比正常点更容易被隔离。作者指出，可以构造一种树结构来有效地隔离每一个样本。正因为异常更容易被隔离，所以它们往往会在树的较浅层就被分离出来，这正是该方法的核心直觉基础。",
            "与统计方法、基于分类的方法、基于聚类的方法、基于距离的方法以及基于密度的方法相比，本文方法主要有以下不同。第一，iTree 的隔离特性使其能够构建部分模型，并以现有方法难以实现的方式利用子采样。由于用于隔离正常点的 iTree 中有很大一部分结构对于异常检测并不必要，因此这些部分无需构建。较小的样本规模反而能生成更好的 iTree，因为它减轻了“淹没效应”和“掩蔽效应”。第二，iForest 在检测异常时不依赖距离度量或密度度量，因此消除了距离型与密度型方法中的主要计算开销。第三，iForest 具有线性时间复杂度、较低常数项和较低内存需求。第四，iForest 具备较强的可扩展性，能够处理超大规模数据以及包含大量无关属性的高维问题。",
            "本文后续结构安排如下：第 2 节通过递归划分数据的 iTree 展示“隔离”是如何起作用的，并提出基于 iTree 的新异常评分；第 3 节说明该方法在处理淹没效应和掩蔽效应时所体现出的特性；第 4 节给出 iTree 和 iForest 的构建算法；第 5 节从 AUC 与处理时间两个角度，将该方法与三种先进异常检测器进行实证比较；第 6 节讨论其效率问题；第 7 节对全文进行总结。",
        ],
    ),
    (
        "2 隔离与隔离树",
        [
            "本文中，“隔离”是指把某个样本从其余样本中分离出来。由于异常具有“少且不同”的特点，因此它们更容易被隔离出来。在由数据诱导形成的随机树中，样本会被不断递归划分，直到所有样本都被隔离。这样的随机划分会让异常样本表现出明显更短的路径长度：一方面，异常数量较少，意味着将它们分离出来通常需要更少的划分次数；另一方面，若某些样本的属性值更具可区分性，它们也更容易在较早阶段被划分出去。因此，当一组随机树整体上对某些点产生更短的路径长度时，这些点就极有可能是异常。",
            "为说明异常在随机划分下更容易被隔离这一思想，论文通过一个示例对正常点与异常点的随机划分过程进行了可视化展示。一般而言，一个正常点需要经历更多次划分才能被隔离；相反，一个异常点通常只需较少的划分次数就能被隔离。在该示例中，划分方式是先随机选择一个属性，再在该属性的最大值与最小值之间随机选择一个切分值。由于递归划分可以表示为树结构，因此隔离一个点所需的划分次数，就等价于从根节点到终止节点的路径长度。由此可知，正常点的路径长度通常大于异常点。",
            "由于每一次划分都是随机生成的，不同的树会形成不同的划分结构。因此，方法会在多棵树上对路径长度取平均，以得到期望路径长度。论文表明，当树的数量增加时，正常点与异常点的平均路径长度都会逐渐收敛；同时也能明显看出，异常点的路径长度整体短于正常样本。这一点构成了 iForest 进行异常评分的直接依据。",
            "定义：隔离树。设 T 为一棵隔离树中的一个节点，则 T 要么是一个没有子节点的外部节点，要么是一个包含一次测试并具有两个子节点的内部节点。该测试由属性 q 和切分值 p 组成，其中条件 q < p 会将数据点划分为左右两个子集。给定一个来自 d 维分布、包含 n 个样本的数据集 X = {x1, ..., xn}，构建隔离树时，通过随机选择属性 q 和切分值 p 来对 X 进行递归划分，直到满足以下条件之一：树达到高度上限、样本数降为 1，或 X 中所有样本的取值完全相同。",
            "iTree 是一棵真二叉树，也就是说树中每个节点要么有零个子节点，要么有两个子节点。若假设所有样本互不相同，那么当 iTree 完全生长后，每个样本都会被隔离到一个外部节点上。此时，外部节点数为 n，内部节点数为 n - 1，总节点数为 2n - 1，因此其内存需求是有界的，并且只会随 n 线性增长。",
            "异常检测任务的目标是给出一个能够反映异常程度的排序。因此，一种自然做法是根据样本的路径长度或异常分数对数据点进行排序，排在前面的样本就更可能是异常。点 x 的路径长度 h(x)，定义为样本 x 在一棵 iTree 中从根节点遍历到某个外部节点时所经过的边数。",
            "任何异常检测方法都需要一个异常评分。由 h(x) 推导评分的难点在于：iTree 的最大可能高度随 n 的增长近似为 n 量级，而平均高度则近似为 log n 量级。由于 iTree 在结构上与二叉搜索树中的“外部节点终止”和“不成功查找”具有对应关系，因此论文借用了二叉搜索树的分析结果来估计 iTree 的平均路径长度，并据此完成标准化，使得不同设定下的异常分数可以进行有意义的比较。",
        ],
    ),
    (
        "3 隔离树的特性",
        [
            "本节描述了 iTree 的特性，以及它在处理“淹没效应”和“掩蔽效应”时所体现出的独特方式。作为一种由多棵隔离树组成的集成方法，iForest 通过较短路径长度来识别异常，同时由多棵树分别充当“专家”，面向不同类型的异常进行检测。由于 iForest 不需要把训练样本中占多数的正常样本全部完全隔离出来，因此它可以在不构建完整正常轮廓的情况下，仅依赖部分模型和较小样本规模就取得良好效果。",
            "与许多现有方法偏好较大采样规模不同，隔离方法在采样规模较小时反而效果更好。过大的采样规模会削弱 iForest 隔离异常的能力，因为大量正常样本会干扰隔离过程，从而降低异常与正常之间的区分度。因此，子采样恰好为 iForest 创造了更有利的工作环境。论文中所说的子采样，是在不放回条件下对样本进行随机抽取。",
            "异常检测领域长期研究“淹没效应”和“掩蔽效应”问题。所谓淹没效应，是指把正常样本错误识别为异常；当正常样本与异常过于接近时，隔离异常所需的划分次数会增加，从而更难区分二者。所谓掩蔽效应，是指异常数量过多而掩盖了它们自身的存在；当异常簇较大且较为密集时，隔离每个异常点同样需要更多划分步骤。在这两种情况下，树上得到的路径长度都会变长，异常也就更难被识别。论文强调，淹没效应和掩蔽效应本质上都与“用于检测的数据过多”有关，而隔离树通过子采样构建部分模型，恰好能够在一定程度上缓解这两类问题。",
        ],
    ),
    (
        "4 基于 iForest 的异常检测",
        [
            "基于 iForest 的异常检测是一个两阶段过程。第一阶段是训练阶段，利用训练集的子样本构建多棵隔离树；第二阶段是测试阶段，将测试样本依次通过这些隔离树，从而为每个样本计算异常分数。",
        ],
    ),
    (
        "4.1 训练阶段",
        [
            "在训练阶段，iTree 通过对给定训练集进行递归划分来构建，直到样本被隔离，或者树达到预先设定的高度上限，此时形成的是一个“部分模型”。树的高度上限 l 由子采样规模 psi 自动确定，即 l = ceiling(log2 psi)，其数值大致对应平均树高。之所以只让树生长到平均高度，是因为方法真正关心的是那些路径长度短于平均值的数据点，而这类点更有可能是异常。",
            "算法 1：iForest(X, t, psi)\n输入：X 为输入数据，t 为树的数量，psi 为子采样规模。\n输出：由 t 棵 iTree 构成的森林。\n1. 初始化 Forest。\n2. 设定高度上限 l = ceiling(log2 psi)。\n3. 对 i 从 1 到 t 重复执行：\n4.     从 X 中抽取大小为 psi 的子样本 X'。\n5.     将 iTree(X', 0, l) 加入 Forest。\n6. 结束循环。\n7. 返回 Forest。",
            "iForest 算法有两个输入参数，分别是子采样规模 psi 和树的数量 t。论文指出，当 psi 增长到某个合适水平后，iForest 的检测结果已经比较稳定，继续增大 psi 不会提升检测性能，反而会增加处理时间与内存开销。根据经验，作者发现把 psi 设为 128 或 256，通常就足以在多种数据集上获得较好的异常检测效果。若无特别说明，论文实验默认采用 psi = 256。",
            "参数 t 用于控制集成中树的数量。论文发现，路径长度通常在 t = 100 之前就已经较好收敛，因此默认实验采用 t = 100。训练过程结束后，系统会得到一组可供后续评估使用的树集合。训练一个 iForest 的时间复杂度为 O(t psi log psi)。",
        ],
    ),
    (
        "4.2 评估阶段",
        [
            "在评估阶段，每个测试样本的异常分数 s 都是由其期望路径长度 E(h(x)) 推导而来。该期望路径长度通过让样本依次穿过 iForest 中的每一棵 iTree 计算得到。借助 PathLength 函数，单棵树中的路径长度 h(x) 可以通过统计样本 x 从根节点遍历到终止节点所经过的边数获得。当样本在某个外部节点处停止，且该节点包含的样本数 Size 大于 1 时，返回值为当前路径长度 e 加上一个调整项 c(Size)。这个调整项用于补偿树因高度受限而未继续展开的子树部分。在获得所有树上的路径长度后，就可以计算对应的异常分数；若希望找出前 m 个异常点，只需按 s 值从大到小排序即可，前 m 个样本即为最可疑的异常样本。",
            "算法 3：PathLength(x, T, e)\n输入：x 为某个样本，T 为一棵 iTree，e 为当前路径长度，首次调用时初始化为 0。\n输出：样本 x 的路径长度。\n1. 若 T 为外部节点，则返回 e + c(T.size)。\n2. 令 a 为 T.splitAtt。\n3. 若 x_a < T.splitValue，则返回 PathLength(x, T.left, e + 1)。\n4. 否则返回 PathLength(x, T.right, e + 1)。",
        ],
    ),
    (
        "5 实证评估",
        [
            "论文共设计了四组实验来评估 iForest。第一组实验将 iForest 与 ORCA、LOF 和随机森林进行比较；第二组实验考察不同子采样规模对检测性能的影响，所使用的是实验中最大的两个数据集；第三组实验尝试通过在每个子样本上进行简单单变量检验、先缩减属性空间的方式，把 iForest 扩展到高维数据场景；第四组实验研究的是训练阶段缺乏异常标签时，该方法是否仍然能够有效工作。上述实验共同用于验证 iForest 的检测能力与计算效率。",
        ],
    ),
]


def set_run_font(run, font_name, size_pt, east_asia=None, bold=False):
    run.font.name = font_name
    run.font.size = Pt(size_pt)
    run.bold = bold
    run._element.rPr.rFonts.set(qn("w:ascii"), font_name)
    run._element.rPr.rFonts.set(qn("w:hAnsi"), font_name)
    if east_asia:
        run._element.rPr.rFonts.set(qn("w:eastAsia"), east_asia)


def add_para(doc, text, font_name, size_pt, east_asia=None, bold=False, align=None, indent=True, space_after=0):
    p = doc.add_paragraph()
    if align is not None:
        p.alignment = align
    p.paragraph_format.line_spacing = 1.0
    p.paragraph_format.space_after = Pt(space_after)
    if indent:
        p.paragraph_format.first_line_indent = Cm(0.74)
    run = p.add_run(text)
    set_run_font(run, font_name, size_pt, east_asia=east_asia, bold=bold)
    return p


def add_heading(doc, text, is_chinese=False):
    font = "宋体" if is_chinese else "Times New Roman"
    east = "宋体" if is_chinese else None
    add_para(doc, text, font, 12 if is_chinese else 10.5, east_asia=east, bold=True, indent=False, space_after=3)


def add_section(doc, title, paras, lang):
    if lang == "en":
        add_heading(doc, title, is_chinese=False)
        for text in paras:
            is_algo = text.startswith("Algorithm")
            font = "Courier New" if is_algo else "Times New Roman"
            add_para(doc, text, font, 10.5, indent=not is_algo)
    else:
        add_heading(doc, title, is_chinese=True)
        for text in paras:
            is_algo = text.startswith("算法")
            font = "Courier New" if is_algo else "宋体"
            east = None if is_algo else "宋体"
            add_para(doc, text, font, 12, east_asia=east, indent=not is_algo)


def main():
    doc = Document()
    section = doc.sections[0]
    section.top_margin = Cm(2.54)
    section.bottom_margin = Cm(2.54)
    section.left_margin = Cm(3.0)
    section.right_margin = Cm(2.5)

    normal_style = doc.styles["Normal"]
    normal_style.paragraph_format.line_spacing = 1.0
    normal_style.paragraph_format.space_after = Pt(0)

    add_para(doc, "附录Ⅰ 英文相关项目资料翻译", "宋体", 14, east_asia="宋体", bold=True, align=WD_ALIGN_PARAGRAPH.CENTER, indent=False, space_after=6)
    add_para(doc, CITATION, "宋体", 12, east_asia="宋体", indent=False, space_after=3)
    add_para(doc, NOTE, "宋体", 12, east_asia="宋体", indent=False, space_after=6)

    add_para(doc, "英文原文（节选）", "宋体", 12, east_asia="宋体", bold=True, align=WD_ALIGN_PARAGRAPH.CENTER, indent=False, space_after=6)
    add_para(doc, EN_TITLE, "Times New Roman", 12, bold=True, align=WD_ALIGN_PARAGRAPH.CENTER, indent=False, space_after=6)
    for title, paras in EN_SECTIONS:
        add_section(doc, title, paras, "en")

    doc.add_paragraph().add_run().add_break(WD_BREAK.PAGE)

    add_para(doc, CN_SUBTITLE, "宋体", 12, east_asia="宋体", bold=True, align=WD_ALIGN_PARAGRAPH.CENTER, indent=False, space_after=6)
    add_para(doc, "《Isolation Forest》中文翻译（对应节选）", "宋体", 12, east_asia="宋体", bold=True, align=WD_ALIGN_PARAGRAPH.CENTER, indent=False, space_after=6)
    for title, paras in CN_SECTIONS:
        add_section(doc, title, paras, "cn")

    doc.save(OUTPUT_PATH)
    print(OUTPUT_PATH)


if __name__ == "__main__":
    main()
