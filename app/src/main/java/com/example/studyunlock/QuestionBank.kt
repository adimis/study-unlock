package com.example.studyunlock

/**
 * 七年级数学 + 英语题库（各 100 道）。
 * 每题格式：题干|选项A|选项B|选项C|选项D|正确索引(0-3)|解析
 */
data class Question(
    val subject: String,
    val stem: String,
    val options: List<String>,
    val answer: Int,
    val explanation: String
)

object QuestionBank {

    private const val MATH = """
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
""".trimIndent()

    private const val ENGLISH = """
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

    val mathQuestions: List<Question> by lazy { parse(MATH, "数学") }
    val englishQuestions: List<Question> by lazy { parse(ENGLISH, "英语") }
    val allQuestions: List<Question> by lazy { mathQuestions + englishQuestions }

    fun randomQuestion(): Question = allQuestions.random()
}
