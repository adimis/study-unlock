package com.example.studyunlock

/**
 * 七年级数学 + 英语题库，共 500 道（数学 250 + 英语 250）。
 * 其中普通题 350 道、难题 150 道（占 30%）。
 * 每题格式：题干|选项A|选项B|选项C|选项D|正确索引(0-3)|解析
 * 抽题逻辑不变：从全部 500 题中随机抽取。
 */
data class Question(
    val subject: String,
    val stem: String,
    val options: List<String>,
    val answer: Int,
    val explanation: String
)

object QuestionBank {

    private val MATH_BASIC = """
计算：(-3)+5 = ？|-8|2|-2|8|1|异号两数相加，取绝对值较大者的符号，5-3=2
计算：(-4)×(-2) = ？|-8|8|6|-6|1|同号两数相乘得正，4×2=8
-7 的绝对值等于？|-7|7|0|1/7|1|负数的绝对值是它的相反数
计算：-2² = ？|4|-4|2|-2|1|先算2²=4，再取相反数得-4
计算：(-2)³ = ？|6|-6|8|-8|3|负数的奇次幂为负，2³=8
下列数中最小的是？|-3|-1|0|2|0|数轴上越靠左越小
若 x 的绝对值等于 3，则 x = ？|3|-3|±3|9|2|绝对值等于3的数有3和-3两个
计算：1/2 + 1/3 = ？|2/5|5/6|1/6|1/5|1|通分得3/6+2/6=5/6
计算：(-12) ÷ 3 = ？|-4|4|-9|36|0|异号相除得负，12÷3=4
下列各数中是无理数的是？|0.5|√2|-3|2/7|1|√2是无限不循环小数
计算：3 - (-2) = ？|1|5|-5|-1|1|减去负数等于加上它的相反数
计算：(-1)^2026 = ？|1|-1|0|2026|0|-1的偶数次幂等于1
数轴上 -3 与 2 之间的距离是？|1|3|5|6|2|距离为两数之差的绝对值，等于5
比较大小：-5 ___ -3|<|>|=|无法比较|0|两个负数，绝对值大的反而小
计算：0 ÷ (-7) = ？|0|-7|7|无意义|0|0除以任何非零数都得0
计算：2.5 × 4 = ？|8|10|12|9|1|2.5×4=10
若 a 的相反数是 5，则 a = ？|5|-5|1/5|-1/5|1|相反数定义
计算：(-0.5)×(-4) = ？|-2|2|0.5|-0.5|1|同号相乘得正
下列说法正确的是？|-3 > -2|-3 < -2|-3 = -2|3 < -2|1|数轴上-3在-2左边
计算：(-24) ÷ (-6) = ？|-4|4|-18|144|1|同号相除得正
近似数 3.14 精确到？|个位|十分位|百分位|千分位|2|最后一位4在百分位上
用科学记数法表示 360000 = ？|3.6×10⁵|36×10⁴|0.36×10⁶|3.6×10⁶|0|a×10ⁿ中1≤a<10
计算：(-2)² = ？|-4|4|-2|2|1|负数的偶数次幂为正
计算：-3 - 2 = ？|-1|1|-5|5|2|同号相加取负号，3+2=5
倒数等于它本身的数是？|0|1|-1|±1|3|1和-1的倒数都是自身
计算：2³ × 2² = ？|2⁵|2⁶|4⁵|32|0|同底数幂相乘，指数相加
下列是单项式的是？|x+1|3x²|2/x|a+b|1|数与字母的积叫单项式
多项式 3x²-2x+1 的常数项是？|3x²|-2x|1|-2|2|不含字母的项是常数项
合并同类项：3a + 2a = ？|5a|6a|5a²|a|0|系数相加，字母部分不变
若 2x = 6，则 x = ？|2|3|4|12|1|方程两边同除以2
解方程 x - 5 = 3，得 x = ？|-2|8|2|-8|1|移项要变号
解方程 3x = 12，得 x = ？|3|4|9|36|1|两边同除以3
解方程 2x + 1 = 7，得 x = ？|2|3|4|8|2|先减1再除以2
方程 x/2 = 4 的解是？|2|4|8|16|2|方程两边同乘2
某数的2倍加3等于11，这个数是？|3|4|5|6|1|设x，2x+3=11，解得x=4
一元一次方程 3x-2 = x+4 的解是？|1|2|3|4|2|移项得2x=6，x=3
若 x=2 是方程 ax-1=3 的解，则 a = ？|1|2|3|4|1|代入得2a-1=3，a=2
下列是一元一次方程的是？|x²=1|2x+3=5|1/x=2|x+y=3|1|未知数次数为1且只有一个未知数
解方程 -2x = 8，得 x = ？|4|-4|16|-16|1|两边同除以-2
解方程 5(x-1) = 10，得 x = ？|2|3|4|11|1|两边除5得x-1=2
同一平面内，两条直线的位置关系有？|平行和相交|平行和垂直|相交和垂直|只有平行|0|平面内两直线平行或相交
经过两点有且只有几条直线？|0|1|2|无数|1|两点确定一条直线
线段的中点把线段分成？|相等的两段|不等的两段|三段|两段|0|中点定义
1周角等于多少度？|90°|180°|270°|360°|3|周角等于360度
1平角等于多少度？|90°|180°|270°|360°|1|平角等于180度
若∠A=35°，则它的余角为？|45°|55°|65°|145°|1|两角互余和为90度
若∠A=35°，则它的补角为？|55°|65°|145°|125°|2|两角互补和为180度
钟表3点整时针与分针的夹角为？|60°|90°|120°|180°|1|3点整成直角
两点之间什么最短？|直线|射线|线段|曲线|2|两点之间线段最短
下列图形中有两个端点的是？|直线|射线|线段|曲线|2|线段有两个端点
若∠1+∠2=90°，则∠1与∠2？|互余|互补|相等|对顶|0|和为90度则互余
若∠1+∠2=180°，则∠1与∠2？|互余|互补|相等|对顶|1|和为180度则互补
对顶角的性质是？|相等|互补|互余|和为180°|0|对顶角相等
两直线平行，同位角？|相等|互补|互余|不确定|0|平行线的性质
两直线平行，内错角？|相等|互补|互余|和为180°|0|平行线的性质
同一平面内，垂直于同一直线的两直线？|平行|相交|重合|垂直|0|平行线的判定
三角形内角和为？|90°|180°|270°|360°|1|三角形内角和定理
直角三角形的两个锐角？|相等|互余|互补|和为180°|1|直角三角形两锐角互余
三角形任意两边之和___第三边|大于|小于|等于|不确定|0|三角形三边关系
若三角形两边长为3和4，则第三边x的范围是？|1<x<7|0<x<7|3<x<4|x>1|0|两边之差<x<两边之和
√9 的值是？|3|-3|±3|81|0|算术平方根为非负数
16的算术平方根是？|4|-4|±4|8|0|算术平方根取正值
若 x²=25，则 x = ？|5|-5|±5|25|2|平方根有正负两个
下列数中是无理数的是？|√4|π|0.333|22/7|1|π是无限不循环小数
点P(3,-2)在第几象限？|一|二|三|四|3|横坐标正、纵坐标负为第四象限
点(-2,0)在？|x轴上|y轴上|原点|第三象限|0|纵坐标为0的点在x轴
点(0,5)在？|x轴上|y轴上|原点|第四象限|1|横坐标为0的点在y轴
点A(1,2)向右平移3个单位后坐标为？|(4,2)|(1,5)|(-2,2)|(1,-1)|0|向右平移横坐标加3
点(2,-3)关于x轴对称的点是？|(-2,-3)|(2,3)|(-2,3)|(3,-2)|1|关于x轴对称横坐标不变
方程组 x+y=5, x-y=1 的解是？|x=3,y=2|x=2,y=3|x=4,y=1|x=1,y=4|0|两式相加得2x=6
方程组 2x+y=7, x-y=2 的解是？|x=3,y=1|x=2,y=3|x=4,y=-1|x=1,y=5|0|相加得3x=9，x=3，y=1
不等式 2x>6 的解集是？|x>3|x<3|x>4|x<4|0|两边同除以正数2
不等式 -2x>6 的解集是？|x>-3|x<-3|x>3|x<3|1|除以负数不等号方向改变
不等式 x+1≥3 的解集是？|x≥2|x≤2|x>2|x<2|0|移项得x≥2
不等式组 x>1 且 x<3 的解集是？|1<x<3|x>1|x<3|无解|0|取两个解集的公共部分
若 a>b，则 a+2 ___ b+2|>|<|=|不确定|0|不等式两边加同一个数，方向不变
若 a>b，则 -a ___ -b|>|<|=|不确定|1|两边乘负数，不等号方向改变
数据 2,3,3,5,7 的众数是？|2|3|5|7|1|出现次数最多的数据是众数
数据 1,2,3,4,5 的平均数是？|2|3|4|5|1|总和15除以5得3
数据 1,2,3,4,5 的中位数是？|2|3|4|5|1|按序排列后中间的数
为了解全班同学身高，应采用？|普查|抽样调查|实验|观察|0|范围小、要求准确时用普查
折线统计图主要反映数据的？|数量多少|变化趋势|占比|分布|1|折线图擅长表现变化趋势
扇形统计图主要反映数据的？|变化趋势|各部分占比|具体数量|最大值|1|扇形图表现部分与整体关系
一组数据的方差反映数据的？|平均水平|波动大小|最大值|中位数|1|方差越大波动越大
计算 a²·a³ = ？|a⁵|a⁶|2a⁵|a|0|同底数幂相乘，指数相加
计算 (a²)³ = ？|a⁵|a⁶|a⁹|a|1|幂的乘方，指数相乘
计算 a⁶÷a² = ？|a³|a⁴|a⁸|a¹²|1|同底数幂相除，指数相减
计算 (2a)² = ？|2a²|4a²|4a|2a|1|积的乘方，每个因式分别乘方
计算 (x+1)(x-1) = ？|x²-1|x²+1|x²-2x+1|x²+2x+1|0|平方差公式
计算 (x+1)² = ？|x²+1|x²+2x+1|x²-2x+1|x²+x+1|1|完全平方公式
因式分解 x²-4 = ？|(x-2)(x+2)|(x-2)²|(x+2)²|x(x-4)|0|平方差公式分解
因式分解 x²+2x+1 = ？|(x+1)²|(x-1)²|x(x+2)+1|(x+1)(x-1)|0|完全平方公式
多边形内角和公式是？|(n-2)×180°|n×180°|(n+2)×180°|360°|0|n边形内角和公式
五边形的内角和是？|360°|540°|720°|900°|1|(5-2)×180°=540°
正六边形每个外角是？|30°|60°|90°|120°|1|任意多边形外角和为360°
若分式 1/(x-2) 有意义，则？|x≠2|x=2|x>2|x<2|0|分母不能为0
计算 (1/2)⁻¹ = ？|-2|2|1/2|-1/2|1|负整数指数幂等于倒数
用科学记数法表示 0.00036 = ？|3.6×10⁻⁴|3.6×10⁴|36×10⁻⁵|0.36×10⁻³|0|小数点右移4位
甲数20，乙数25，甲比乙少百分之几？|20%|25%|80%|5%|0|(25-20)/25=20%
商品原价100元，打8折后售价？|20元|80元|120元|8元|1|100×0.8=80元
计算：(-15)+13=？|4|-2|-8|-5|1|异号两数相加：13-15=-2
计算：(-3)+10=？|10|1|7|4|2|异号两数相加：10-3=7
计算：(-2)+3=？|1|3|0|-1|0|异号两数相加：3-2=1
计算：(-2)+17=？|15|11|14|16|0|异号两数相加：17-2=15
计算：(-9)+11=？|7|2|1|5|1|异号两数相加：11-9=2
计算：(-18)+18=？|-2|0|4|-3|1|异号两数相加：18-18=0
计算：(-12)+17=？|5|6|0|10|0|异号两数相加：17-12=5
计算：(-11)+8=？|0|1|-2|-3|3|异号两数相加：8-11=-3
计算：-14-(6)=？|-20|-14|-15|-21|0|减去6等于加上-6，结果是-20
计算：-10-(10)=？|-17|-15|-14|-20|3|减去10等于加上-10，结果是-20
计算：-8-(12)=？|-22|-26|-20|-25|2|减去12等于加上-12，结果是-20
计算：0-(6)=？|-3|0|-10|-6|3|减去6等于加上-6，结果是-6
计算：-7-(5)=？|-7|-11|-16|-12|3|减去5等于加上-5，结果是-12
计算：-7-(12)=？|-20|-19|-17|-15|1|减去12等于加上-12，结果是-19
计算：(-11)×(8)=？|-88|-81|-84|-90|0|两数相乘，-11×8=-88
计算：(-2)×(-4)=？|6|8|10|13|1|两数相乘，-2×-4=8
计算：(-8)×(7)=？|-48|-64|-60|-56|3|两数相乘，-8×7=-56
计算：(3)×(-3)=？|-4|-9|-5|-7|1|两数相乘，3×-3=-9
计算：(-9)×(10)=？|-85|-90|-87|-97|1|两数相乘，-9×10=-90
计算：(8)×(-12)=？|-104|-103|-102|-96|3|两数相乘，8×-12=-96
计算：(-2)×(-7)=？|11|19|17|14|3|两数相乘，-2×-7=14
计算：(5)×(8)=？|34|33|43|40|3|两数相乘，5×8=40
计算：(40)÷5=？|12|8|11|9|1|(40)÷5=8
计算：(-56)÷8=？|-7|-3|-6|-2|0|(-56)÷8=-7
计算：(18)÷9=？|7|2|1|-1|1|(18)÷9=2
计算：(24)÷6=？|8|2|-1|4|3|(24)÷6=4
计算：(48)÷6=？|8|5|9|10|0|(48)÷6=8
计算：3^2=？|7|15|16|9|3|3的2次幂=9
计算：5^3=？|129|115|121|125|3|5的3次幂=125
计算：6^3=？|208|211|209|216|3|6的3次幂=216
计算：4^3=？|64|62|67|60|0|4的3次幂=64
解方程：7x-9=-37，x=？|-2|-4|0|-7|1|两边化简得7x=-28，所以x=-4
解方程：3x-8=19，x=？|12|9|13|6|1|两边化简得3x=27，所以x=9
解方程：7x-8=-57，x=？|-9|-4|-6|-7|3|两边化简得7x=-49，所以x=-7
解方程：5x+8=8，x=？|1|0|4|2|1|两边化简得5x=0，所以x=0
解方程：7x-5=-12，x=？|2|1|-1|0|2|两边化简得7x=-7，所以x=-1
解方程：2x+10=10，x=？|1|-4|-3|0|3|两边化简得2x=0，所以x=0
解方程：2x+10=6，x=？|-2|1|-4|-3|0|两边化简得2x=-4，所以x=-2
解方程：2x-7=-23，x=？|-6|-8|-7|-10|1|两边化简得2x=-16，所以x=-8
解方程：5x-9=-24，x=？|1|-6|-3|-4|2|两边化简得5x=-15，所以x=-3
解方程：2x-2=16，x=？|8|12|9|7|2|两边化简得2x=18，所以x=9
解方程：3x-8=-2，x=？|4|2|6|3|1|两边化简得3x=6，所以x=2
解方程：8x-8=-80，x=？|-5|-7|-9|-13|2|两边化简得8x=-72，所以x=-9
解方程：4x=4，x=？|0|4|1|2|2|两边化简得4x=4，所以x=1
解方程：2x+2=18，x=？|8|7|12|9|0|两边化简得2x=16，所以x=8
解方程：2x-5=-13，x=？|0|-1|-7|-4|3|两边化简得2x=-8，所以x=-4
计算：a^3·a^5=？|a^15|a^-2|2a^8|a^8|3|同底数幂相乘，指数相加：3+5=8
计算：a^3·a^2=？|a^5|2a^5|a^1|a^6|0|同底数幂相乘，指数相加：3+2=5
计算：a^4·a^4=？|2a^8|a^16|a^0|a^8|3|同底数幂相乘，指数相加：4+4=8
计算：a^2·a^3=？|2a^5|a^5|a^6|a^-1|1|同底数幂相乘，指数相加：2+3=5
计算：a^4·a^3=？|a^1|a^7|2a^7|a^12|1|同底数幂相乘，指数相加：4+3=7
计算：(a^3)^5=？|a^8|a^15|a^6|a^4|1|幂的乘方，指数相乘：3×5=15
计算：(a^3)^4=？|a^6|a^4|a^12|a^7|2|幂的乘方，指数相乘：3×4=12
计算：(a^4)^5=？|a^8|a^9|a^5|a^20|3|幂的乘方，指数相乘：4×5=20
计算：(a^2)^3=？|a^4|a^6|a^5|a^3|1|幂的乘方，指数相乘：2×3=6
计算：(a^2)^4=？|a^6|a^4|a^3|a^8|3|幂的乘方，指数相乘：2×4=8
若∠A=50°，则它的余角是？|130°|50°|40°|140°|2|互余两角之和为90°，90°- 50°=40°
若∠A=45°，则它的余角是？|60°|30°|135°|45°|3|互余两角之和为90°，90°- 45°=45°
若∠A=30°，则它的余角是？|120°|150°|60°|30°|2|互余两角之和为90°，90°- 30°=60°
若∠A=25°，则它的余角是？|115°|155°|25°|65°|3|互余两角之和为90°，90°- 25°=65°
若∠A=40°，则它的余角是？|50°|140°|130°|40°|0|互余两角之和为90°，90°- 40°=50°
若∠A=35°，则它的余角是？|35°|125°|55°|145°|2|互余两角之和为90°，90°- 35°=55°
若∠A=20°，则它的补角是？|160°|200°|70°|20°|0|互补两角之和为180°，180°- 20°=160°
若∠A=40°，则它的补角是？|220°|40°|50°|140°|3|互补两角之和为180°，180°- 40°=140°
若∠A=110°，则它的补角是？|-20°|290°|110°|70°|3|互补两角之和为180°，180°- 110°=70°
若∠A=80°，则它的补角是？|10°|100°|80°|260°|1|互补两角之和为180°，180°- 80°=100°
10边形的内角和是？|1440°|2160°|1800°|720°|0|n边形内角和=(n-2)×180°=(10-2)×180°=1440°
4边形的内角和是？|720°|360°|1080°|180°|1|n边形内角和=(n-2)×180°=(4-2)×180°=360°
6边形的内角和是？|720°|1080°|360°|1440°|0|n边形内角和=(n-2)×180°=(6-2)×180°=720°
数据3,6,9,12的平均数是？|9|6|7.5|10|2|平均数=(3+6+9+12)÷4=7.5
数据4,4,5,7,7,7的中位数是？|4|5|7|6|3|排序后中间两数为5和7，中位数6
扇形统计图中，圆心角360°表示？|一半|四分之一|整体100%|最大值|2|扇形图整个圆代表总体100%
掷一枚均匀硬币，正面朝上的概率是？|1/4|1/2|1|1/3|1|硬币有正反两面，等可能
计算：(-8)-(-3)=？|11|-5|5|-11|1|减去-3等于加3，-8+3=-5
计算：12÷(-4)=？|-3|-8|3|48|0|异号相除得负，12÷4=3
    """.trimIndent()

    private val MATH_HARD = """
若│x-(1)│=3，则x的值是？|4或-2|4|-2|x=1+3或x=3|0|由x-(1)=±3得x=4或x=-2（易漏一解）
若│x-(5)│=8，则x的值是？|13|13或-3|x=5+8或x=8|-3|1|由x-(5)=±8得x=13或x=-3（易漏一解）
若│x-(6)│=7，则x的值是？|x=6+7或x=7|-1|13或-1|13|2|由x-(6)=±7得x=13或x=-1（易漏一解）
若│x-(-2)│=7，则x的值是？|5或-9|-9|5|x=-2+7或x=7|0|由x-(-2)=±7得x=5或x=-9（易漏一解）
若│x-(1)│=2，则x的值是？|x=1+2或x=2|3或-1|3|-1|1|由x-(1)=±2得x=3或x=-1（易漏一解）
若│x-(-7)│=3，则x的值是？|-4或-10|-10|x=-7+3或x=3|-4|0|由x-(-7)=±3得x=-4或x=-10（易漏一解）
若│x-(-7)│=7，则x的值是？|x=-7+7或x=7|0或-14|-14|0|1|由x-(-7)=±7得x=0或x=-14（易漏一解）
若│x-(-5)│=5，则x的值是？|-10|0|x=-5+5或x=5|0或-10|3|由x-(-5)=±5得x=0或x=-10（易漏一解）
若│x-(-8)│=6，则x的值是？|-2|x=-8+6或x=6|-14|-2或-14|3|由x-(-8)=±6得x=-2或x=-14（易漏一解）
若│x-(-4)│=8，则x的值是？|x=-4+8或x=8|-12|4或-12|4|2|由x-(-4)=±8得x=4或x=-12（易漏一解）
若│x-(0)│=8，则x的值是？|-8|8|x=0+8或x=8|8或-8|3|由x-(0)=±8得x=8或x=-8（易漏一解）
若│x-(-8)│=3，则x的值是？|-5或-11|-5|-11|x=-8+3或x=3|0|由x-(-8)=±3得x=-5或x=-11（易漏一解）
若│x-(-1)│=5，则x的值是？|4或-6|x=-1+5或x=5|4|-6|0|由x-(-1)=±5得x=4或x=-6（易漏一解）
若│x-(-5)│=7，则x的值是？|2|x=-5+7或x=7|-12|2或-12|3|由x-(-5)=±7得x=2或x=-12（易漏一解）
若│x-(1)│=4，则x的值是？|-3|5|5或-3|x=1+4或x=4|2|由x-(1)=±4得x=5或x=-3（易漏一解）
数轴上A表示-4，B表示6，点P到A、B距离相等，则P表示？|5|-1|2|1|3|P是AB中点：(-4+6)÷2=1
数轴上点A表示-2，点B表示4，将A向右移动几个单位到B？|-6|4|6|2|2|4-(-2)=6
若│a│=5，│b│=3，且a>b，则a-b的值是？|2或8|8|2|-2|0|a=5,b=3得2；a=5,b=-3得8（分类讨论）
若│m+2│=3，则m=？|1|-5|1或-5|5或-1|2|m+2=±3，得m=1或-5
若a<0<b<c，则下列大小关系正确的是？|a<b<c|c<b<a|b<a<c|a<c<b|0|负数小于正数，b<c
若x的绝对值是它本身，则x是？|负数|零|正数|非负数|3|x≥0时│x│=x
已知│a-1│+│b+2│=0，则a+b=？|1|-3|-1|3|2|两个非负数之和为0，各项为0：a=1,b=-2
若│3-x│=x-3，则x的取值范围是？|x≥3|x≤3|x<3|x>3|0|3-x≤0，即x≥3
方程│x-1│=2的解是？|3或-1|-1|1或-3|3|0|x-1=±2
若a、b在数轴上位置为b<0<a且│b│>a，则a+b___0|<|=|≥|>|0|负数绝对值更大，和为负
若关于x的方程2x+a=3的解是负数，则a的范围是？|a<3|a>-3|a<-3|a>3|3|x=(3-a)/2<0，得a>3
若方程3x-1=2x+a的解是正数，则a___-1|≥|>|=|<|1|x=a+1>0，得a>-1
已知x=2是方程ax+3=9的解，则a=？|3|4|2|6|0|代入得2a+3=9，a=3
若(x-1)与(3-2x)互为相反数，则x=？|-2|2|3|1|1|两数和为0：(x-1)+(3-2x)=2-x=0，得x=2
某数的一半比它本身小5，这个数是？|15|5|10|20|2|设x，x-x/2=5，x=10
甲乙两数和为30，甲比乙的2倍少3，乙是？|19|12|11|10|2|设乙x，甲2x-3，3x-3=30，x=11
一件商品先涨价20%再降价20%，现价与原价相比？|降低了2%|提高了4%|不变|降低了4%|3|1.2×0.8=0.96
从甲地到乙地，去时速度60km/h，回时40km/h，往返平均速度是？|45km/h|52km/h|50km/h|48km/h|3|平均速度=总路程÷总时间=2÷(1/60+1/40)=48
一项工程甲单独做12天完成，乙单独做18天完成，合作需要几天？|8天|7.2天|15天|7天|1|1÷(1/12+1/18)=7.2
某班男生人数是女生的3/4，女生比男生多8人，全班多少人？|32人|56人|48人|64人|1|设女生x，x-3x/4=8，x=32，全班56
钟表在3点30分时，时针与分针的夹角是？|60°|90°|105°|75°|3|分针180°，时针105°，差75°
钟表在4点整时，时针与分针的夹角是？|60°|150°|90°|120°|3|4×30°=120°
若∠AOB=70°，OC平分∠AOB，则∠AOC=？|20°|35°|140°|70°|1|角平分线分得一半
一个角的补角比它的余角大多少度？|不确定|45°|180°|90°|3|(180-x)-(90-x)=90
若∠1+∠2=180°，∠2+∠3=180°，则∠1与∠3？|互补|互余|和为180°|相等|3|同角的补角相等
三角形两边长分别为3和8，第三边x的范围是？|x>5|x<11|5<x<11|3<x<8|2|两边之差<x<两边之和
等腰三角形的两边长为4和9，则周长是？|13|17|22|17或22|2|腰只能为9（4+4<9不成立），周长22
等腰三角形的一个角是50°，则它的顶角是？|50°或80°|80°|65°|50°|0|50°可为顶角或底角，分类讨论
三角形中∠A=∠B=2∠C，则∠C=？|45°|60°|36°|30°|2|5∠C=180°，∠C=36°
直角三角形两锐角之比为2:3，则较小锐角是？|54°|36°|45°|30°|1|90°按2:3分，较小36°
若多边形内角和是1080°，则它是几边形？|7边形|9边形|6边形|8边形|3|(n-2)×180=1080，n=8
正多边形每个外角是40°，则它是几边形？|9边形|12边形|10边形|8边形|0|外角和360°，360÷40=9
两直线平行，同旁内角和为？|360°|90°|180°|相等|2|平行线同旁内角互补
若∠1与∠2互补且∠1=3∠2，则∠2=？|30°|45°|60°|90°|1|设∠2=x，则3x+x=180°，x=45°
点到直线的距离是指？|直线长度|斜线段长|垂线段的长度|任意线段长|2|垂线段最短，其长度即距离
若a>b，则下列不等式一定成立的是？|a-3<b-3|a/2<b/2|-a>-b|a+3>b+3|3|不等式两边加同一个数方向不变
不等式3x-2≤7的正整数解有几个？|无数个|2个|3个|4个|2|x≤3，正整数1,2,3
不等式组 x>2 且 x<5 的整数解有几个？|3个|4个|无数个|2个|3|整数解为3,4
若不等式(a-1)x>2的解集是x<2/(a-1)，则a___1|>|<|≥|=|1|不等号变号说明a-1<0
已知方程组 x+y=7, x-y=1，则xy=？|8|12|14|10|1|解得x=4,y=3，xy=12
若x+2y=5，则3x+6y-1=？|13|10|15|14|3|整体代入3(x+2y)-1=15-1=14
若a+b=3，ab=2，则a²+b²=？|13|9|7|5|3|(a+b)²-2ab=9-4=5
若x-1/x=3，则x²+1/x²=？|9|13|7|11|3|(x-1/x)²=x²-2+1/x²=9，故=11
观察数列2,5,10,17,26,…，第6项是？|40|37|36|35|1|规律n²+1，第6项36+1=37
观察数列1,1,2,3,5,8,…，第8项是？|21|34|18|13|0|斐波那契数列，第8项21
若定义a⊕b=2a-b，则3⊕5=？|8|1|-1|11|1|2×3-5=1
计算1+2+3+…+100的值是？|5100|5000|4950|5050|3|100×101÷2=5050
计算1-2+3-4+…+99-100的值是？|50|-100|-50|0|2|每两项为-1，共50组
2的个位数字是2，2²个位4，2³个位8，则2¹⁰的个位数字是？|2|4|8|6|1|个位循环2,4,8,6，10÷4余2，取4
若一列数满足a₁=1，a(n+1)=2an+1，则a₃=？|7|5|3|9|0|a₂=3，a₃=7
若(x+1)²=x²+2x+1，则(x+1)²-(x-1)²=？|4|2x|2|4x|3|展开相减得4x
若m+n=5，mn=6，则m²+n²=？|13|25|17|11|0|25-12=13
若3ᵃ=9，3ᵇ=27，则3^(a+b)=？|36|81|729|243|3|a=2,b=3，3⁵=243
若a²=4，b²=9，ab<0，则a+b=？|-5|1或-1|13|5|1|a=±2,b=∓3，和为±1
已知数据2,4,6,8,x的平均数是5，则x=？|6|8|4|5|3|总和25，20+x=25
数轴上点P表示-1，与P相距4个单位点表示？|5或-3|3|3或-5|-5|2|分左右两侧：-1+4=3，-1-4=-5
若a+b=0且ab<0，则a与b的关系是？|都为正数|都为0|相等|互为相反数且不为0|3|和为0说明相反数，积<0说明异号非零
若a²=9且b²=16，则a+b的最大值是？|5|25|-7|7|3|a=3,b=4时最大为7
若2x-3与5-x互为相反数，则x=？|8/3|-2|0|2|1|两数和为0：2x-3+5-x=x+2=0
一件商品降价20%后是80元，原价是？|120元|96元|100元|64元|2|原价×0.8=80，原价100
    """.trimIndent()

    private val ENGLISH_BASIC = """
— Good morning! — ____ |Good morning!|Good afternoon!|Good evening!|Good night!|0|早上好应答早上好
— How are you? — ____ |I'm fine, thanks.|I'm ten.|It's a book.|My name is Tom.|0|询问身体状况
— What's your name? — ____ |My name is Lily.|I'm fine.|It's red.|Yes, I am.|0|询问姓名
I ____ a student.|am|is|are|be|0|主语I后用am
He ____ my friend.|am|is|are|be|1|第三人称单数用is
They ____ students.|am|is|are|be|2|复数主语用are
She ____ a nice girl.|am|is|are|be|1|she后用is
This ____ my book.|am|is|are|be|1|this作主语视为单数
These ____ my books.|am|is|are|be|2|these作主语视为复数
— Nice to meet you! — ____ |Nice to meet you, too.|Thank you.|Sorry.|Goodbye.|0|初次见面的礼貌用语
— How old are you? — ____ |I'm twelve.|I'm fine.|It's Monday.|I'm a student.|0|询问年龄
— What color is it? — ____ |It's red.|It's a pen.|I'm OK.|Yes, it is.|0|询问颜色
— What's this? — ____ |It's a book.|I'm Tom.|It's fine.|Yes.|0|询问物品
I have ____ apple.|a|an|the|/|1|元音音素前用an
He is ____ teacher.|a|an|the|/|0|辅音音素前用a
____ you like bananas?|Do|Does|Are|Is|0|主语you用助动词Do
____ she like apples?|Do|Does|Are|Is|1|第三人称单数用Does
He ____ like vegetables.|don't|doesn't|isn't|aren't|1|第三人称单数否定用doesn't
I ____ have a soccer ball.|don't|doesn't|am not|isn't|0|第一人称否定用don't
— Do you have a pen? — Yes, I ____.|do|does|am|have|0|助动词提问用助动词回答
My father ____ to work every day.|go|goes|going|went|1|第三人称单数动词加es
I ____ TV in the evening.|watch|watches|watching|watched|0|一般现在时主语I用原形
She ____ books every day.|read|reads|reading|readed|1|第三人称单数加s
Look! The boy ____ football.|play|plays|is playing|played|2|Look提示现在进行时
Listen! They ____ songs.|sing|sings|are singing|sang|2|Listen提示现在进行时
I ____ my homework now.|do|does|am doing|did|2|now提示现在进行时
He ____ to school by bike yesterday.|go|goes|went|going|2|yesterday提示一般过去时
We ____ to the park last Sunday.|go|goes|went|going|2|last Sunday提示一般过去时
I ____ breakfast at seven every morning.|have|has|having|had|0|一般现在时主语I
She ____ lunch at twelve.|have|has|having|had|1|第三人称单数have变has
This is ____ book.|my|me|I|mine|0|形容词性物主代词修饰名词
The book is ____.|my|me|I|mine|3|名词性物主代词单独使用
____ is my mother.|She|Her|Hers|Him|0|主格作主语
I like ____ very much.|he|him|his|she|1|动词后用宾格
____ name is Tom.|He|His|Him|She|1|形容词性物主代词修饰name
These are my ____.|friend|friends|friendes|friend's|1|复数名词加s
There are three ____ on the table.|box|boxs|boxes|boxies|2|box复数加es
I have two ____.|knife|knifes|knives|knife's|2|以fe结尾变ves
The ____ are playing in the park.|child|childs|children|childrens|2|child的复数是children
He is a ____.|man|men|mans|mens|0|单数用man
There is a map ____ the wall.|in|on|at|to|1|挂在墙上用on
The cat is ____ the table.|in|under|on|at|1|under表示在下方
I go to school ____ bike.|by|on|in|with|0|by+交通工具表示方式
We have lunch ____ noon.|in|at|on|for|1|具体时间点用at
My birthday is ____ May.|in|on|at|to|0|月份前用in
I get up ____ six o'clock.|in|at|on|to|1|具体时刻用at
The book is ____ the desk and the chair.|between|among|in|on|0|两者之间用between
— ____ is the pen? — It's five yuan.|How much|How many|What|Where|0|询问价格用How much
— ____ pens do you have? — Three.|How much|How many|What|Where|1|询问数量用How many
— ____ is your bag? — It's black.|What color|How old|Where|Whose|0|询问颜色
— ____ is the weather today? — Sunny.|What|How|Why|Where|1|How is the weather
— ____ do you go to school? — By bus.|What|How|Why|When|1|询问交通方式用How
— ____ is your birthday? — It's on June 1st.|What|When|Where|Who|1|询问日期用When
— ____ is that girl? — She's my sister.|What|Who|Where|How|1|询问人物用Who
— ____ book is this? — It's mine.|Who|Whose|What|Which|1|询问归属用Whose
I can ____ English.|speak|say|tell|talk|0|说某种语言用speak
He can ____ a story.|speak|say|tell|talk|2|讲故事用tell
Don't ____ in class.|talk|say|speak|tell|0|交谈用talk
Please ____ "hello" to him.|say|speak|tell|talk|0|say后接说的具体内容
I usually ____ up at six.|get|gets|getting|got|0|一般现在时主语I用原形
My sister is good ____ math.|at|in|on|with|0|be good at擅长
I'm interested ____ music.|in|at|on|with|0|be interested in对…感兴趣
Thank you ____ your help.|for|to|with|at|0|thank you for因…感谢
He is afraid ____ dogs.|of|to|with|at|0|be afraid of害怕
I'm looking forward ____ seeing you.|to|at|for|with|0|look forward to期待
This movie is very ____.|interest|interested|interesting|interests|2|形容事物用-ing
I am ____ in the book.|interest|interested|interesting|interests|1|形容人感受用-ed
She is a ____ girl.|beauty|beautiful|beautifully|beauties|1|形容词修饰名词
He runs ____.|quick|quickly|quickest|quicker|1|副词修饰动词
This is the ____ book I have ever read.|good|better|best|well|2|ever提示用最高级
Tom is ____ than his brother.|tall|taller|tallest|the tallest|1|than提示用比较级
It's ____ today than yesterday.|cold|colder|coldest|the coldest|1|than提示用比较级
I have ____ apples than you.|many|more|most|much|1|many的比较级是more
The weather is getting ____.|warm|warmer|warmest|warmly|1|get后接比较级表示变化
— Can you swim? — Yes, I ____.|can|can't|do|am|0|情态动词提问用情态动词回答
You ____ be quiet in the library.|can|must|may|need|1|must表示必须
You ____ smoke here. It's dangerous.|mustn't|needn't|can|may|0|mustn't表示禁止
— Must I finish it now? — No, you ____.|mustn't|needn't|can't|shouldn't|1|must提问否定回答用needn't
I ____ go to school by bus, but today I walk.|usually|never|seldom|hardly|0|usually表示通常
He ____ watches TV. He is busy.|often|usually|always|seldom|3|seldom表示很少
— Where is your father? — He ____ to Shanghai.|has gone|has been|went|goes|0|has gone表示去了未回
I ____ to Beijing twice.|have been|have gone|went|go|0|have been表示去过
By the time I got there, the film ____.|started|had started|has started|starts|1|过去的过去用过去完成时
If it ____ tomorrow, we will stay at home.|rain|rains|will rain|rained|1|时间状语从句主将从现
I don't know ____ he will come.|that|if|what|which|1|if表示是否
The girl ____ is standing there is my sister.|who|which|what|whom|0|定语从句指人用who
This is the book ____ I bought yesterday.|who|which|what|whose|1|定语从句指物用which
He asked me ____ I was busy.|that|if|what|which|1|if表示是否
— I'm sorry I'm late. — ____|That's all right.|You're welcome.|Thank you.|Goodbye.|0|回应道歉
— Thank you very much. — ____|You're welcome.|I'm sorry.|That's right.|See you.|0|回应感谢
— Happy birthday! — ____|Thank you!|The same to you.|Happy birthday!|Good luck!|0|回应生日祝福
— See you tomorrow! — ____|See you!|Hello!|Good morning!|Sorry!|0|告别用语
— Can I help you? — ____|Yes, please.|No, I can't.|You can.|I can.|0|购物场景用语
— How much is the T-shirt? — ____|It's 50 yuan.|They are 50.|It's red.|Size M.|0|询问价格
— What's the date today? — ____|It's Monday.|It's June 1st.|It's sunny.|It's 8 o'clock.|1|询问日期
— What day is it today? — ____|It's Monday.|It's June 1st.|It's sunny.|It's 8 o'clock.|0|询问星期
PRC means ____.|中华人民共和国|美国|英国|联合国|0|People's Republic of China
WTO means ____.|世界贸易组织|世界卫生组织|联合国|国际奥委会|0|World Trade Organization
UFO means ____.|不明飞行物|联合国|美国|电子邮件|0|Unidentified Flying Object
The opposite of "expensive" is ____.|cheap|dear|costly|high|0|expensive意为昂贵，反义词为cheap
I ___ a middle school student.|be|am|is|are|1|主语I后用am
My parents ___ teachers.|be|am|is|are|3|复数主语用are
___ your father a doctor?|Is|Are|Do|Am|0|father是第三人称单数
This is ___ English book.|the|a|/|an|3|English以元音音素开头
I have ___ pencil box.|a|the|an|/|0|pencil以辅音音素开头
___ is my friend, Tom.|She|He|His|Him|1|主格作主语
The pen is ___.|I|me|my|mine|3|名词性物主代词单独使用
This is ___ bag.|mine|I|my|me|2|形容词性物主代词修饰名词
I like ___ very much.|it|it's|its|they|0|动词后用宾格
___ are my books.|It|This|These|That|2|复数用these
There ___ a map on the wall.|are|am|be|is|3|there be就近原则，a map单数
There ___ two books on the desk.|are|be|is|am|0|two books复数
I have ___ brothers.|two|second|the two|twice|0|表示数量用基数词
September is the ___ month of a year.|ninth|nine|nineteen|nineth|0|序数词ninth
There are ___ days in a week.|seven|seventh|the seven|seven's|0|数量用基数词
These are my ___.|friendes|friend's|friend|friends|3|复数名词加s
I have three ___.|boxies|boxs|boxes|box|2|box复数加es
There are two ___ on the farm.|sheepes|sheep|a sheep|sheeps|1|sheep单复数同形
The ___ are playing outside.|children|child|childs|childs'|0|child复数是children
I'd like two ___.|tomatos|tomato|tomatoes|tomatoes'|2|tomato复数加es
My father ___ to work every day.|went|go|goes|going|2|第三人称单数加es
She ___ books every evening.|reading|read|readed|reads|3|第三人称单数加s
We ___ TV after dinner.|watch|watching|watched|watches|0|主语we用原形
The cat ___ fish.|liked|like|liking|likes|3|第三人称单数加s
They ___ in the park now.|play|played|plays|are playing|3|now提示现在进行时
Look! The girl ___.|will sing|sang|is singing|sings|2|Look提示现在进行时
Listen! The birds ___.|are singing|sings|sing|sang|0|Listen提示现在进行时
I ___ my homework now.|am doing|do|did|does|0|now提示现在进行时
He ___ to Beijing yesterday.|went|go|goes|will go|0|yesterday提示一般过去时
We ___ to the park last Sunday.|went|go|goes|will go|0|last Sunday提示过去时
She ___ a new dress last week.|bought|will buy|buy|buys|0|last week提示过去时
They ___ football yesterday afternoon.|played|play|are playing|plays|0|过去时间用过去式
I ___ up at six every morning.|getting|gets|get|got|2|every morning一般现在时
My sister ___ up at seven.|got|get|gets|getting|2|第三人称单数
___ you like apples?|Are|Is|Do|Does|2|主语you用do
___ she like bananas?|Do|Does|Are|Is|1|第三人称单数用does
He ___ like vegetables.|don't|doesn't|aren't|isn't|1|第三人称单数否定
I ___ have a car.|isn't|don't|doesn't|am not|1|第一人称否定用don't
— Do you have a ruler? — Yes, I ___.|does|have|am|do|3|助动词提问用助动词回答
I can ___ English.|speak|tell|talk|say|0|说语言用speak
He can ___ a story.|talk|speak|tell|say|2|讲故事用tell
Please ___ hello to him.|say|tell|talk|speak|0|say后接具体内容
Don't ___ in class.|talk|tell|say|speak|0|交谈用talk
There is a map ___ the wall.|on|in|to|at|0|挂在墙上用on
The cat is ___ the table.|in|under|at|to|1|在桌子下方用under
I go to school ___ bike.|by|in|on|with|0|by+交通工具
We have lunch ___ noon.|at|on|for|in|0|具体时间点用at
My birthday is ___ May.|at|in|on|to|1|月份前用in
I get up ___ six o'clock.|at|in|to|on|0|具体时刻用at
The book is ___ the desk and the chair.|between|among|on|in|0|两者之间用between
I'm good ___ math.|at|on|in|with|0|be good at
I'm interested ___ music.|with|in|on|at|1|be interested in
Thank you ___ your help.|with|to|at|for|3|thank you for
He is afraid ___ dogs.|at|of|to|with|1|be afraid of
This movie is very ___.|interest|interesting|interested|interests|1|形容事物用-ing
I am ___ in the book.|interests|interest|interested|interesting|2|形容人用-ed
She is a ___ girl.|beautifully|beauties|beautiful|beauty|2|形容词修饰名词
He runs ___.|quicker|quick|quickest|quickly|3|副词修饰动词
Tom is ___ than his brother.|taller|tall|tallest|the tallest|0|than提示比较级
This is the ___ book I have ever read.|good|well|best|better|2|ever提示最高级
I have ___ apples than you.|much|more|many|most|1|many的比较级是more
— How much is the pen? — ___|I'm five.|Yes, it is.|It's fine.|It's five yuan.|3|询问价格
— How many books do you have? — ___|Three.|It's a book.|Three yuan.|Yes, I do.|0|询问数量
— What color is your bag? — ___|A bag.|Fine.|Black.|Yes, it is.|2|询问颜色
— What day is it today? — ___|June 1st.|Sunny.|Monday.|Eight o'clock.|2|询问星期
— What's the date today? — ___|June 1st.|Sunny.|Monday.|Eight o'clock.|0|询问日期
— Who is that girl? — ___|She's fine.|She's my sister.|It's a girl.|Yes, she is.|1|询问人物
— Where is your father? — ___|Yes, he is.|He is at home.|He is a doctor.|He is fine.|1|询问地点
— Can you swim? — ___|No, I don't.|Yes, I do.|Yes, I am.|Yes, I can.|3|情态动词提问
— Thank you very much. — ___|I'm sorry.|That's right.|See you.|You're welcome.|3|回应感谢
— See you tomorrow! — ___|Hello!|See you!|Good morning!|Sorry!|1|告别用语
WTO means ___.|世界贸易组织|联合国|国际奥委会|世界卫生组织|0|World Trade Organization
UFO means ___.|电子邮件|美国|不明飞行物|联合国|2|Unidentified Flying Object
The opposite of "expensive" is ___.|high|dear|cheap|costly|2|expensive反义词是cheap
— How old are you? — ___|I'm fine.|My name is Tom.|It's Monday.|I'm twelve.|3|询问年龄
    """.trimIndent()

    private val ENGLISH_HARD = """
By the time she got to the station, the train ___.|left|has left|had left|would leave|2|过去的过去用过去完成时
I ___ you as soon as I arrive there.|will call|call|am calling|called|0|as soon as主将从现
She ___ for ten years.|is a teacher|has been a teacher|was a teacher|became a teacher|1|for+时间段用延续性现在完成时
When I ___ home, my mother was cooking.|got|have got|will get|get|0|when引导过去时间点
They ___ here since last month.|are living|lived|live|have lived|3|since提示现在完成时
The film ___ for 10 minutes when we arrived.|started|has been on|had been on|was starting|2|延续性 + 过去的过去
I ___ my homework when the phone rang.|was doing|did|have done|will do|0|过去某时正在进行
He ___ to the USA twice.|has gone|goes|has been|went|2|have been to表示去过已回
— Where is Tom? — He ___ to the library.|has been|has gone|went|goes|1|has gone to表示去了未回
If I ___ you, I would take the chance.|am|was|will be|were|3|虚拟语气If I were you
She said she ___ busy at that moment.|is|was|will be|has been|1|宾语从句时态呼应
The sun ___ in the east.|will rise|is rising|rises|rose|2|客观真理用一般现在时
By next year, I ___ English for five years.|will study|studied|will have studied|have studied|2|将来完成时
The teacher told us that light ___ faster than sound.|traveled|will travel|is traveling|travels|3|客观真理用一般现在时
I ___ never ___ to Japan.|have; been|am; going|have; gone|was; go|0|have been to表示去过
I don't know ___ he will come tomorrow.|which|that|whether|what|2|whether表示是否
The man ___ is speaking is our teacher.|who|whom|which|what|0|定语从句指人作主语用who
This is the house ___ I lived last year.|what|where|which|that|1|先行词是地点且从句缺状语用where
I still remember the day ___ we first met.|what|which|when|that|2|先行词是时间用when
___ he said is true.|What|That|Who|Which|0|主语从句缺宾语用what
The reason ___ he was late is that it rained.|that|what|why|which|2|reason后用why引导定语从句
I know the boy ___ father is a doctor.|whose|which|that|who|0|所属关系用whose
He asked me ___ I had been to Beijing.|that|what|if|which|2|if表示是否
The book, ___ cover is blue, is mine.|what|that|which|whose|3|非限制性定语从句所属用whose
___ you work hard, you will succeed.|Because|If|Unless|Though|1|条件状语从句
I won't go ___ it rains.|whether|unless|though|if|3|unless=if not
This is the best film ___ I have ever seen.|what|which|who|that|3|先行词有最高级修饰用that
___ is known to all, the earth moves around the sun.|As|What|It|That|0|as引导非限制性定语从句
I have no idea ___ he will come.|which|whether|what|that|1|同位语从句用whether
The girl ___ is standing there is my sister.|what|who|which|whom|1|指人作主语用who
He ___ be at home. The lights are on.|must|shouldn't|needn't|can't|0|有依据的肯定推测用must
The book ___ be Tom's. His name is on it.|must|may|can't|need|0|有证据的肯定推测
She ___ be at work. It's Sunday today.|can't|need|should|must|0|否定推测用can't
You ___ worry about it. I've done it.|can't|needn't|mustn't|shouldn't|1|needn't表示不必
You ___ play with fire. It's dangerous.|needn't|mustn't|may not|couldn't|1|mustn't表示禁止
— Must I go now? — No, you ___.|needn't|can't|mustn't|shouldn't|0|must提问否定回答用needn't
If I ___ more time, I would help you.|will have|have|had|had had|2|与现在事实相反的虚拟
I wish I ___ fly like a bird.|will|can|am|could|3|wish后虚拟语气
He suggested that we ___ there early.|arrived|arrive|will arrive|arrives|1|suggest后(should)+动词原形
It's high time we ___ home.|have gone|go|will go|went|3|It's high time后接过去式
This question is ___ than that one.|difficulter|difficultly|more difficult|most difficult|2|多音节比较级用more
Of the three, Tom runs ___.|more fast|fast|faster|fastest|3|三者比较用最高级
The more you read, ___ you will know.|more|much|the most|the more|3|the more...the more结构
He is ___ of the two boys.|tall|the tallest|taller|the taller|3|两者中较…用the+比较级
The weather is getting ___ and ___.|colder; colder|colder; cold|cold; cold|more cold; more cold|0|比较级and比较级
She sings ___ than her sister.|most beautifully|beautifuler|beautifully|more beautifully|3|副词比较级用more
This box is ___ heavier than that one.|too|quite|very|much|3|much修饰比较级
He is one of ___ students in our class.|the best|better|the better|good|0|one of the+最高级+复数
China is ___ than Japan.|large|more large|largest|larger|3|large比较级加r
I enjoy ___ music.|listening to|to listen|listen|listened|0|enjoy doing
He decided ___ abroad.|studying|to study|study|studied|1|decide to do
I have a lot of homework ___.|doing|do|to do|done|2|不定式作后置定语
She was made ___ the room.|clean|to clean|cleaned|cleaning|1|make sb do被动加to
I saw him ___ football when I passed.|to play|playing|play|played|1|see sb doing
___ English well, he practices every day.|Learning|Learned|To learn|Learn|2|不定式表目的
The boy ___ there is my brother.|stand|to stand|standing|stood|2|现在分词作定语
I'm looking forward to ___ you.|see|seeing|saw|seen|1|look forward to doing
He is used to ___ up early.|got|gets|get|getting|3|be used to doing
Used to ___ in the morning?|get up|getting up|got up|gets up|0|used to do
The price of the book is very ___.|expensive|dear|costly|high|3|价格高低用high/low
This coat is too ___. I can't afford it.|high|expensive|big|tall|1|物品贵用expensive
I ___ 100 yuan for the book.|paid|spent|took|cost|0|pay money for sth
The book ___ me 20 yuan.|paid|cost|spent|took|1|sth cost sb money
It ___ me two hours to finish the work.|cost|paid|took|spent|2|It takes sb time to do
I ___ two hours reading yesterday.|spent|took|paid|cost|0|spend time doing
I have ___ homework to do.|too much|much too|too many|many too|0|不可数用too much
He is ___ tall.|so much|too many|too much|much too|3|修饰形容词用much too
The little boy is ___ young ___ go to school.|so; that|too; to|very; to|quite; to|1|too...to太…而不能
The box is ___ heavy ___ I can't carry it.|so; that|too; to|very; that|such; that|0|so...that如此…以至于
I don't like this shirt. Please show me ___.|another|others|the other|other|0|另一个用another
I have two brothers. One is a doctor, ___ is a teacher.|other|the other|another|others|1|两者中另一个
— I failed the exam. — ___|Congratulations!|Good luck!|Well done!|Cheer up!|3|鼓励对方
— Would you mind opening the window? — ___|Yes, I would.|No, thanks.|Sorry, I can't.|Of course not.|3|不介意的应答
— I'm going to have a test tomorrow. — ___|Have a good time!|Congratulations!|Best wishes!|Good luck!|3|考试祝福
— What do you think of the movie? — ___|Not at all.|It's wonderful.|I think so.|Yes, please.|1|表达看法
    """.trimIndent()

    private fun parse(raw: String, subject: String): List<Question> = raw.lines()
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .mapNotNull { line ->
            val p = line.split("|")
            if (p.size >= 7) {
                Question(
                    subject = subject,
                    stem = p[0],
                    options = listOf(p[1], p[2], p[3], p[4]),
                    answer = p[5].toIntOrNull()?.coerceIn(0, 3) ?: 0,
                    explanation = p[6]
                )
            } else null
        }

    val mathQuestions: List<Question> by lazy { parse(MATH_BASIC, "数学") + parse(MATH_HARD, "数学") }
    val englishQuestions: List<Question> by lazy { parse(ENGLISH_BASIC, "英语") + parse(ENGLISH_HARD, "英语") }
    val allQuestions: List<Question> by lazy { mathQuestions + englishQuestions }
    val hardQuestions: List<Question> by lazy { parse(MATH_HARD, "数学") + parse(ENGLISH_HARD, "英语") }
    val basicQuestions: List<Question> by lazy { parse(MATH_BASIC, "数学") + parse(ENGLISH_BASIC, "英语") }

    fun randomQuestion(): Question = allQuestions.random()
}
