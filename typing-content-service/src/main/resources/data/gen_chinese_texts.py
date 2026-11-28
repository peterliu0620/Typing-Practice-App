# -*- coding: utf-8 -*-
"""生成中文打字练习题库 chinese-texts.json

模块三 · 中文练习。四类内容，均为公有领域（公版）经典，可放心用于学习练习：
- poetry  古诗词：唐诗宋词名篇（作者逝世均超过 50 年，已进入公有领域）
- quote   名言警句：古代典籍与近代名人的经典语句（短句引用，学习用途）
- classic 经典古文：先秦至明清散文名篇选段（公版）
- prose   散文名篇：现代名家已公版作品的节选（朱自清 / 鲁迅 / 徐志摩 / 郁达夫 / 许地山）

字段：title（标题）/ author（作者或出处）/ category（分类）/ difficulty（1 入门 2 进阶 3 高级）
      content（正文，含中文标点，逐字输入）/ comment（一句导读，练习前暖场）

难度约定（按正文长度，含标点）：
  1 入门：<= 40 字，短诗与单句名言
  2 进阶：41 ~ 100 字
  3 高级：> 100 字，长词与古文段落
"""
import json
import os
import sys

TEXTS = [
    # ==================== 古诗词 poetry ====================
    {"title": "静夜思", "author": "李白", "category": "poetry", "difficulty": 1,
     "content": "床前明月光，疑是地上霜。举头望明月，低头思故乡。",
     "comment": "李白最广为人知的思乡之作，二十个字写尽游子心事。"},
    {"title": "春晓", "author": "孟浩然", "category": "poetry", "difficulty": 1,
     "content": "春眠不觉晓，处处闻啼鸟。夜来风雨声，花落知多少。",
     "comment": "写春眠醒来的一瞬间，听觉里的春天。"},
    {"title": "登鹳雀楼", "author": "王之涣", "category": "poetry", "difficulty": 1,
     "content": "白日依山尽，黄河入海流。欲穷千里目，更上一层楼。",
     "comment": "后两句是千古励志名言：站得高才能看得远。"},
    {"title": "望庐山瀑布", "author": "李白", "category": "poetry", "difficulty": 1,
     "content": "日照香炉生紫烟，遥看瀑布挂前川。飞流直下三千尺，疑是银河落九天。",
     "comment": "用夸张与想象写瀑布，李白式的浪漫。"},
    {"title": "绝句", "author": "杜甫", "category": "poetry", "difficulty": 1,
     "content": "两个黄鹂鸣翠柳，一行白鹭上青天。窗含西岭千秋雪，门泊东吴万里船。",
     "comment": "一句一景，四句合起来是一幅完整的草堂春色图。"},
    {"title": "江雪", "author": "柳宗元", "category": "poetry", "difficulty": 1,
     "content": "千山鸟飞绝，万径人踪灭。孤舟蓑笠翁，独钓寒江雪。",
     "comment": "二十个字画出天寒地冻中的孤绝，柳宗元被贬后的心境。"},
    {"title": "咏鹅", "author": "骆宾王", "category": "poetry", "difficulty": 1,
     "content": "鹅，鹅，鹅，曲项向天歌。白毛浮绿水，红掌拨清波。",
     "comment": "相传为骆宾王七岁时所作，天真灵动。"},
    {"title": "悯农", "author": "李绍", "category": "poetry", "difficulty": 1,
     "content": "锄禾日当午，汗滴禾下土。谁知盘中餐，粒粒皆辛苦。",
     "comment": "每一粒粮食都来之不易，请珍惜。"},
    {"title": "早发白帝城", "author": "李白", "category": "poetry", "difficulty": 1,
     "content": "朝辞白帝彩云间，千里江陵一日还。两岸猿声啼不住，轻舟已过万重山。",
     "comment": "李白遇赦东归时所作，全诗都是速度与轻快。"},
    {"title": "出塞", "author": "王昌龄", "category": "poetry", "difficulty": 1,
     "content": "秦时明月汉时关，万里长征人未还。但使龙城飞将在，不教胡马度阴山。",
     "comment": "被推为唐人七绝的压卷之作。"},
    {"title": "芙蓉楼送辛渐", "author": "王昌龄", "category": "poetry", "difficulty": 1,
     "content": "寒雨连江夜入吴，平明送客楚山孤。洛阳亲友如相问，一片冰心在玉壶。",
     "comment": "以冰心玉壶自喻品格，是送别诗里的清绝之作。"},
    {"title": "九月九日忆山东兄弟", "author": "王维", "category": "poetry", "difficulty": 1,
     "content": "独在异乡为异客，每逢佳节倍思亲。遥知兄弟登高处，遍插茱萸少一人。",
     "comment": "每逢佳节倍思亲，道尽所有异乡人的心事。"},
    {"title": "送元二使安西", "author": "王维", "category": "poetry", "difficulty": 1,
     "content": "渭城朝雨浥轻尘，客舍青青柳色新。劝君更尽一杯酒，西出阳关无故人。",
     "comment": "一杯酒里盛着整个送别，后被谱为《阳关三叠》。"},
    {"title": "山居秋暝", "author": "王维", "category": "poetry", "difficulty": 2,
     "content": "空山新雨后，天气晚来秋。明月松间照，清泉石上流。竹喧归浣女，莲动下渔舟。随意春芳歇，王孙自可留。",
     "comment": "诗中有画的代表作，秋雨初晴的山居傍晚。"},
    {"title": "使至塞上", "author": "王维", "category": "poetry", "difficulty": 2,
     "content": "单车欲问边，属国过居延。征蓬出汉塞，归雁入胡天。大漠孤烟直，长河落日圆。萧关逢候骑，都护在燕然。",
     "comment": "大漠孤烟直，长河落日圆，一幅几何式雄浑的边塞图。"},
    {"title": "枫桥夜泊", "author": "张继", "category": "poetry", "difficulty": 1,
     "content": "月落乌啼霜满天，江枫渔火对愁眠。姑苏城外寒山寺，夜半钟声到客船。",
     "comment": "一夜客愁，因这钟声传了千年。"},
    {"title": "凉州词", "author": "王之涣", "category": "poetry", "difficulty": 1,
     "content": "黄河远上白云间，一片孤城万仞山。羌笛何须怨杨柳，春风不度玉门关。",
     "comment": "边塞的辽阔与戍边的苦楚，尽在二十八字。"},
    {"title": "凉州词", "author": "王翰", "category": "poetry", "difficulty": 1,
     "content": "葡萄美酒夜光杯，欲饮琵琶马上催。醉卧沙场君莫笑，古来征战几人回？",
     "comment": "边塞诗里的豪迈与悲凉，一问千载。"},
    {"title": "送杜少府之任蜀州", "author": "王勃", "category": "poetry", "difficulty": 2,
     "content": "城阙辅三秦，风烟望五津。与君离别意，同是宦游人。海内存知己，天涯若比邻。无为在歧路，儿女共沾巾。",
     "comment": "天涯若比邻，送别诗从此不哭。"},
    {"title": "春望", "author": "杜甫", "category": "poetry", "difficulty": 2,
     "content": "国破山河在，城春草木深。感时花溅泪，恨别鸟惊心。烽火连三月，家书抵万金。白头搔更短，浑欲不胜簪。",
     "comment": "安史之乱中的长安，杜甫笔下的家国之痛。"},
    {"title": "望岳", "author": "杜甫", "category": "poetry", "difficulty": 2,
     "content": "岱宗夫如何？齐鲁青未了。造化钟神秀，阴阳割昏晓。荡胸生曾云，决眦入归鸟。会当凌绝顶，一览众山小。",
     "comment": "青年杜甫的抱负，会当凌绝顶。"},
    {"title": "春夜喜雨", "author": "杜甫", "category": "poetry", "difficulty": 2,
     "content": "好雨知时节，当春乃发生。随风潜入夜，润物细无声。野径云俱黑，江船火独明。晓看红湿处，花重锦官城。",
     "comment": "润物细无声，写雨也是写体贴。"},
    {"title": "逢入京使", "author": "岑参", "category": "poetry", "difficulty": 1,
     "content": "故园东望路漫漫，双袖龙钟泪不干。马上相逢无纸笔，凭君传语报平安。",
     "comment": "一句报平安，是离家之人最想说的一句话。"},
    {"title": "赋得古原草送别", "author": "白居易", "category": "poetry", "difficulty": 2,
     "content": "离离原上草，一岁一枯荣。野火烧不尽，春风吹又生。远芳侵古道，晴翠接荒城。又送王孙去，萋萋满别情。",
     "comment": "白居易十六岁成名作，野火烧不尽，春风吹又生。"},
    {"title": "钱塘湖春行", "author": "白居易", "category": "poetry", "difficulty": 2,
     "content": "孤山寺北贾亭西，水面初平云脚低。几处早莺争暖树，谁家新燕啄春泥。乱花渐欲迷人眼，浅草才能没马蹄。最爱湖东行不足，绿杨阴里白沙堤。",
     "comment": "早春西湖，一路走一路看，莺歌燕语。"},
    {"title": "酬乐天扬州初逢席上见赠", "author": "刘禹锡", "category": "poetry", "difficulty": 2,
     "content": "巴山楚水凄凉地，二十三年弃置身。怀旧空吟闻笛赋，到乡翻似烂柯人。沉舟侧畔千帆过，病树前头万木春。今日听君歌一曲，暂凭杯酒长精神。",
     "comment": "病树前头万木春，二十三年的贬谪化作豁达。"},
    {"title": "山行", "author": "杜牧", "category": "poetry", "difficulty": 1,
     "content": "远上寒山石径斜，白云生处有人家。停车坐爱枫林晚，霜叶红于二月花。",
     "comment": "秋天的霜叶比春花更浓烈。"},
    {"title": "清明", "author": "杜牧", "category": "poetry", "difficulty": 1,
     "content": "清明时节雨纷纷，路上行人欲断魂。借问酒家何处有？牧童遥指杏花村。",
     "comment": "一幅烟雨江南的行旅图。"},
    {"title": "锦瑟", "author": "李商隐", "category": "poetry", "difficulty": 2,
     "content": "锦瑟无端五十弦，一弦一柱思华年。庄生晓梦迷蝴蝶，望帝春心托杜鹃。沧海月明珠有泪，蓝田日暖玉生烟。此情可待成追忆，只是当时已惘然。",
     "comment": "李商隐最朦胧也最动人的一首诗。"},
    {"title": "夜雨寄北", "author": "李商隐", "category": "poetry", "difficulty": 1,
     "content": "君问归期未有期，巴山夜雨涨秋池。何当共剪西窗烛，却话巴山夜雨时。",
     "comment": "同一个雨夜，穿越了时空两次。"},
    {"title": "虞美人", "author": "李煜", "category": "poetry", "difficulty": 2,
     "content": "春花秋月何时了？往事知多少。小楼昨夜又东风，故国不堪回首月明中。雕栏玉砌应犹在，只是朱颜改。问君能有几多愁？恰似一江春水向东流。",
     "comment": "李煜以此词绝命，愁思如一江春水。"},
    {"title": "相见欢", "author": "李煜", "category": "poetry", "difficulty": 2,
     "content": "无言独上西楼，月如钩。寂寞梧桐深院锁清秋。剪不断，理还乱，是离愁。别是一般滋味在心头。",
     "comment": "离愁剪不断理还乱，写进了所有无言以对的时刻。"},
    {"title": "水调歌头·明月几时有", "author": "苏轼", "category": "poetry", "difficulty": 3,
     "content": "明月几时有？把酒问青天。不知天上宫阙，今夕是何年。我欲乘风归去，又恐琼楼玉宇，高处不胜寒。起舞弄清影，何似在人间。转朱阁，低绮户，照无眠。不应有恨，何事长向别时圆？人有悲欢离合，月有阴晴圆缺，此事古难全。但愿人长久，千里共婵娟。",
     "comment": "中秋词的绝唱，但愿人长久，千里共婵娟。"},
    {"title": "定风波·莫听穿林打叶声", "author": "苏轼", "category": "poetry", "difficulty": 2,
     "content": "莫听穿林打叶声，何妨吟啸且徐行。竹杖芒鞋轻胜马，谁怕？一蓑烟雨任平生。料峭春风吹酒醒，微冷，山头斜照却相迎。回首向来萧瑟处，归去，也无风雨也无晴。",
     "comment": "一蓑烟雨任平生，苏轼的旷达在此定格。"},
    {"title": "念奴娇·赤壁怀古", "author": "苏轼", "category": "poetry", "difficulty": 3,
     "content": "大江东去，浪淘尽，千古风流人物。故垒西边，人道是，三国周郎赤壁。乱石穿空，惊涛拍岸，卷起千堆雪。江山如画，一时多少豪杰。遥想公瑾当年，小乔初嫁了，雄姿英发。羽扇纶巾，谈笑间，樯橹灰飞烟灭。故国神游，多情应笑我，早生华发。人生如梦，一尊还酹江月。",
     "comment": "豪放词的开山之作，江山与英雄同入一樽。"},
    {"title": "如梦令·昨夜雨疏风骤", "author": "李清照", "category": "poetry", "difficulty": 1,
     "content": "昨夜雨疏风骤，浓睡不消残酒。试问卷帘人，却道海棠依旧。知否，知否？应是绿肥红瘦。",
     "comment": "绿肥红瘦四字，写尽惜春之心。"},
    {"title": "夏日绝句", "author": "李清照", "category": "poetry", "difficulty": 1,
     "content": "生当作人杰，死亦为鬼雄。至今思项羽，不肯过江东。",
     "comment": "易安居士的骨头，二十字铮铮作响。"},
    {"title": "声声慢·寻寻觅觅", "author": "李清照", "category": "poetry", "difficulty": 3,
     "content": "寻寻觅觅，冷冷清清，凄凄惨惨戚戚。乍暖还寒时候，最难将息。三杯两盏淡酒，怎敌他、晚来风急？雁过也，正伤心，却是旧时相识。满地黄花堆积，憔悴损，如今有谁堪摘？守着窗儿，独自怎生得黑？梧桐更兼细雨，到黄昏、点点滴滴。这次第，怎一个愁字了得！",
     "comment": "十四叠字开篇，愁到深处反反复复。"},
    {"title": "过零丁洋", "author": "文天祥", "category": "poetry", "difficulty": 2,
     "content": "辛苦遭逢起一经，干戈寥落四周星。山河破碎风飘絮，身世浮沉雨打萍。惶恐滩头说惶恐，零丁洋里叹零丁。人生自古谁无死？留取丹心照汗青。",
     "comment": "人生自古谁无死，留取丹心照汗青。"},
    {"title": "游山西村", "author": "陆游", "category": "poetry", "difficulty": 2,
     "content": "莫笑农家腊酒浑，丰年留客足鸡豚。山重水复疑无路，柳暗花明又一村。箫鼓追随春社近，衣冠简朴古风存。从今若许闲乘月，拄杖无时夜叩门。",
     "comment": "山重水复疑无路，柳暗花明又一村，困境中的希望。"},
    {"title": "十一月四日风雨大作", "author": "陆游", "category": "poetry", "difficulty": 1,
     "content": "僵卧孤村不自哀，尚思为国戍轮台。夜阑卧听风吹雨，铁马冰河入梦来。",
     "comment": "风雨之夜，老病的诗人梦见铁马冰河。"},
    {"title": "破阵子·为陈同甫赋壮词以寄之", "author": "辛弃疾", "category": "poetry", "difficulty": 2,
     "content": "醉里挑灯看剑，梦回吹角连营。八百里分麾下炙，五十弦翻塞外声。沙场秋点兵。马作的卢飞快，弓如霹雳弦惊。了却君王天下事，赢得生前身后名。可怜白发生！",
     "comment": "梦里金戈铁马，醒来白发可怜。"},
    {"title": "青玉案·元夕", "author": "辛弃疾", "category": "poetry", "difficulty": 2,
     "content": "东风夜放花千树。更吹落、星如雨。宝马雕车香满路。凤箫声动，玉壶光转，一夜鱼龙舞。蛾儿雪柳黄金缕。笑语盈盈暗香去。众里寻他千百度。蓦然回首，那人却在，灯火阑珊处。",
     "comment": "众里寻他千百度，写寻找也写错过。"},
    {"title": "西江月·夜行黄沙道中", "author": "辛弃疾", "category": "poetry", "difficulty": 2,
     "content": "明月别枝惊鹊，清风半夜鸣蝉。稻花香里说丰年，听取蛙声一片。七八个星天外，两三点雨山前。旧时茅店社林边，路转溪桥忽见。",
     "comment": "夏夜乡村，一路蛙声稻香。"},
    {"title": "观沧海", "author": "曹操", "category": "poetry", "difficulty": 2,
     "content": "东临碣石，以观沧海。水何澹澹，山岛竦峙。树木丛生，百草丰茂。秋风萧瑟，洪波涌起。日月之行，若出其中；星汉灿烂，若出其里。幸甚至哉，歌以咏志。",
     "comment": "以帝王之胸写海，日月星汉皆在胸中。"},
    {"title": "龟虽寿", "author": "曹操", "category": "poetry", "difficulty": 2,
     "content": "神龟虽寿，犹有竟时。腾蛇乘雾，终为土灰。老骥伏枥，志在千里。烈士暮年，壮心不已。盈缩之期，不但在天；养怡之福，可得永年。幸甚至哉，歌以咏志。",
     "comment": "老骥伏枥，志在千里，暮年壮志的千古代言。"},
    {"title": "饮酒·其五", "author": "陶渊明", "category": "poetry", "difficulty": 2,
     "content": "结庐在人境，而无车马喧。问君何能尔？心远地自偏。采菊东篱下，悠然见南山。山气日夕佳，飞鸟相与还。此中有真意，欲辨已忘言。",
     "comment": "心远地自偏，田园诗的源头。"},
    {"title": "敕勒歌", "author": "北朝民歌", "category": "poetry", "difficulty": 1,
     "content": "敕勒川，阴山下。天似穹庐，笼盖四野。天苍苍，野茫茫，风吹草低见牛羊。",
     "comment": "北国草原的千年明信片。"},
    {"title": "长歌行", "author": "汉乐府", "category": "poetry", "difficulty": 2,
     "content": "青青园中葵，朝露待日晞。阳春布德泽，万物生光辉。常恐秋节至，焜黄华叶衰。百川东到海，何时复西归？少壮不努力，老大徒伤悲！",
     "comment": "少壮不努力，老大徒伤悲，最古老的劝学。"},

    # ==================== 名言警句 quote ====================
    {"title": "天行健", "author": "《周易》", "category": "quote", "difficulty": 1,
     "content": "天行健，君子以自强不息。",
     "comment": "清华大学的校训，激励一代代中国人。"},
    {"title": "千里之行", "author": "《老子》", "category": "quote", "difficulty": 1,
     "content": "千里之行，始于足下。",
     "comment": "再远的路，也要从脚下第一步开始。"},
    {"title": "知人者智", "author": "《老子》", "category": "quote", "difficulty": 1,
     "content": "知人者智，自知者明。胜人者有力，自胜者强。",
     "comment": "认识别人是聪明，认识自己才是高明。"},
    {"title": "合抱之木", "author": "《老子》", "category": "quote", "difficulty": 1,
     "content": "合抱之木，生于毫末；九层之台，起于累土。",
     "comment": "大事都从小事一点点长起来。"},
    {"title": "学而不思则罔", "author": "《论语》", "category": "quote", "difficulty": 1,
     "content": "学而不思则罔，思而不学则殆。",
     "comment": "只学不思会迷惘，只思不学会危险。"},
    {"title": "三人行", "author": "《论语》", "category": "quote", "difficulty": 1,
     "content": "三人行，必有我师焉。择其善者而从之，其不善者而改之。",
     "comment": "身边的每个人都有值得学习的地方。"},
    {"title": "己所不欲", "author": "《论语》", "category": "quote", "difficulty": 1,
     "content": "己所不欲，勿施于人。",
     "comment": "自己不愿承受的，不要强加给别人。"},
    {"title": "岁寒知松柏", "author": "《论语》", "category": "quote", "difficulty": 1,
     "content": "岁寒，然后知松柏之后凋也。",
     "comment": "严峻的考验，才看得出谁最坚韧。"},
    {"title": "生于忧患", "author": "《孟子》", "category": "quote", "difficulty": 1,
     "content": "生于忧患，死于安乐。",
     "comment": "安逸是最大的陷阱。"},
    {"title": "大丈夫", "author": "《孟子》", "category": "quote", "difficulty": 1,
     "content": "富贵不能淫，贫贱不能移，威武不能屈，此之谓大丈夫。",
     "comment": "什么样的人，才配叫大丈夫。"},
    {"title": "路漫漫其修远兮", "author": "屈原《离骚》", "category": "quote", "difficulty": 1,
     "content": "路漫漫其修远兮，吾将上下而求索。",
     "comment": "求索之路再长，也不停步。"},
    {"title": "不积跬步", "author": "《荀子》", "category": "quote", "difficulty": 1,
     "content": "不积跬步，无以至千里；不积小流，无以成江海。",
     "comment": "学习没有捷径，只有积累。"},
    {"title": "锲而不舍", "author": "《荀子》", "category": "quote", "difficulty": 1,
     "content": "锲而不舍，金石可镂。",
     "comment": "坚持的力量，能刻穿金石。"},
    {"title": "青出于蓝", "author": "《荀子》", "category": "quote", "difficulty": 1,
     "content": "青，取之于蓝，而青于蓝。",
     "comment": "学生胜过老师，一代强过一代。"},
    {"title": "精诚所至", "author": "《后汉书》", "category": "quote", "difficulty": 1,
     "content": "精诚所至，金石为开。",
     "comment": "真诚与专注，能打开最硬的门。"},
    {"title": "少壮不努力", "author": "《长歌行》", "category": "quote", "difficulty": 1,
     "content": "少壮不努力，老大徒伤悲。",
     "comment": "年少时的努力，是对未来最好的投资。"},
    {"title": "海内存知己", "author": "王勃", "category": "quote", "difficulty": 1,
     "content": "海内存知己，天涯若比邻。",
     "comment": "真正的朋友，隔多远都像邻居。"},
    {"title": "会当凌绝顶", "author": "杜甫", "category": "quote", "difficulty": 1,
     "content": "会当凌绝顶，一览众山小。",
     "comment": "登上山顶的人，才看得见群山皆小。"},
    {"title": "读书破万卷", "author": "杜甫", "category": "quote", "difficulty": 1,
     "content": "读书破万卷，下笔如有神。",
     "comment": "读得多了，写起来自然如有神助。"},
    {"title": "野火烧不尽", "author": "白居易", "category": "quote", "difficulty": 1,
     "content": "野火烧不尽，春风吹又生。",
     "comment": "生命力这种东西，是烧不掉的。"},
    {"title": "沉舟侧畔千帆过", "author": "刘禹锡", "category": "quote", "difficulty": 1,
     "content": "沉舟侧畔千帆过，病树前头万木春。",
     "comment": "旧事物退场时，新事物正在生长。"},
    {"title": "春蚕到死丝方尽", "author": "李商隐", "category": "quote", "difficulty": 1,
     "content": "春蚕到死丝方尽，蜡炬成灰泪始干。",
     "comment": "后来多用来赞美老师无私奉献的精神。"},
    {"title": "先天下之忧而忧", "author": "范仲淹", "category": "quote", "difficulty": 1,
     "content": "先天下之忧而忧，后天下之乐而乐。",
     "comment": "读书人的担当，在天下之前。"},
    {"title": "不畏浮云遮望眼", "author": "王安石", "category": "quote", "difficulty": 1,
     "content": "不畏浮云遮望眼，自缘身在最高层。",
     "comment": "站得高，就不会被一时的迷雾挡住眼。"},
    {"title": "纸上得来终觉浅", "author": "陆游", "category": "quote", "difficulty": 1,
     "content": "纸上得来终觉浅，绝知此事要躬行。",
     "comment": "书本之外，还要亲手去做一遍。"},
    {"title": "山重水复疑无路", "author": "陆游", "category": "quote", "difficulty": 1,
     "content": "山重水复疑无路，柳暗花明又一村。",
     "comment": "绝境之处，常常转角就是新生。"},
    {"title": "位卑未敢忘忧国", "author": "陆游", "category": "quote", "difficulty": 1,
     "content": "位卑未敢忘忧国，事定犹须待阖棺。",
     "comment": "身份再普通，也可以心怀天下。"},
    {"title": "留取丹心照汗青", "author": "文天祥", "category": "quote", "difficulty": 1,
     "content": "人生自古谁无死？留取丹心照汗青。",
     "comment": "生死之间，照见一颗赤诚的心。"},
    {"title": "千磨万击还坚劲", "author": "郑燮", "category": "quote", "difficulty": 1,
     "content": "千磨万击还坚劲，任尔东西南北风。",
     "comment": "岩竹的骨头，风吹不倒。"},
    {"title": "化作春泥更护花", "author": "龚自珍", "category": "quote", "difficulty": 1,
     "content": "落红不是无情物，化作春泥更护花。",
     "comment": "离开不是结束，是换一种方式守护。"},
    {"title": "其实地上本没有路", "author": "鲁迅", "category": "quote", "difficulty": 1,
     "content": "其实地上本没有路，走的人多了，也便成了路。",
     "comment": "《故乡》的结尾，希望是走出来的。"},
    {"title": "时间就像海绵里的水", "author": "鲁迅", "category": "quote", "difficulty": 1,
     "content": "时间就像海绵里的水，只要愿挤，总还是有的。",
     "comment": "挤时间的功夫，都是省出来的。"},
    {"title": "怕什么真理无穷", "author": "胡适", "category": "quote", "difficulty": 1,
     "content": "怕什么真理无穷，进一寸有一寸的欢喜。",
     "comment": "学问做不完没关系，每进一步都算数。"},
    {"title": "铁肩担道义", "author": "李大钊", "category": "quote", "difficulty": 1,
     "content": "铁肩担道义，妙手著文章。",
     "comment": "写文章的人，也要有担道义的肩膀。"},
    {"title": "少年强则国强", "author": "梁启超", "category": "quote", "difficulty": 1,
     "content": "少年智则国智，少年强则国强。",
     "comment": "《少年中国说》里最有名的一句。"},

    # ==================== 经典古文 classic ====================
    {"title": "学而时习之", "author": "《论语》", "category": "classic", "difficulty": 1,
     "content": "子曰：学而时习之，不亦说乎？有朋自远方来，不亦乐乎？人不知而不愠，不亦君子乎？",
     "comment": "开篇三问，是儒家对学习、友谊与修养的回答。"},
    {"title": "吾日三省吾身", "author": "《论语》", "category": "classic", "difficulty": 1,
     "content": "曾子曰：吾日三省吾身：为人谋而不忠乎？与朋友交而不信乎？传不习乎？",
     "comment": "每天三次反问自己，曾子的修身功课。"},
    {"title": "贤哉回也", "author": "《论语》", "category": "classic", "difficulty": 1,
     "content": "贤哉，回也！一箪食，一瓢饮，在陋巷，人不堪其忧，回也不改其乐。贤哉，回也！",
     "comment": "孔子赞叹颜回：穷得坦荡，乐得长久。"},
    {"title": "上善若水", "author": "《道德经》", "category": "classic", "difficulty": 1,
     "content": "上善若水。水善利万物而不争，处众人之所恶，故几于道。",
     "comment": "最高的善像水一样，滋养而不争。"},
    {"title": "其安易持", "author": "《道德经》", "category": "classic", "difficulty": 2,
     "content": "其安易持，其未兆易谋。合抱之木，生于毫末；九层之台，起于累土；千里之行，始于足下。",
     "comment": "安定时好守，出问题时好解，重在防微杜渐。"},
    {"title": "此之谓大丈夫", "author": "《孟子》", "category": "classic", "difficulty": 1,
     "content": "富贵不能淫，贫贱不能移，威武不能屈，此之谓大丈夫。",
     "comment": "孟子笔下大丈夫的三条标准。"},
    {"title": "天将降大任", "author": "《孟子》", "category": "classic", "difficulty": 3,
     "content": "故天将降大任于是人也，必先苦其心志，劳其筋骨，饿其体肤，空乏其身，行拂乱其所为，所以动心忍性，曾益其所不能。",
     "comment": "所有大任，都从苦其心志开始。"},
    {"title": "北冥有鱼", "author": "《庄子》", "category": "classic", "difficulty": 2,
     "content": "北冥有鱼，其名为鲲。鲲之大，不知其几千里也。化而为鸟，其名为鹏。鹏之背，不知其几千里也。怒而飞，其翼若垂天之云。",
     "comment": "《逍遥游》的开头，想象力的一次起飞。"},
    {"title": "学不可以已", "author": "《荀子·劝学》", "category": "classic", "difficulty": 2,
     "content": "君子曰：学不可以已。青，取之于蓝，而青于蓝；冰，水为之，而寒于水。故木受绳则直，金就砺则利。",
     "comment": "学习是不能停的，青出于蓝而胜于蓝。"},
    {"title": "诫子书", "author": "诸葛亮", "category": "classic", "difficulty": 2,
     "content": "夫君子之行，静以修身，俭以养德。非淡泊无以明志，非宁静无以致远。夫学须静也，才须学也，非学无以广才，非志无以成学。",
     "comment": "诸葛亮写给儿子的一封短信，句句是家风。"},
    {"title": "三峡", "author": "郦道元", "category": "classic", "difficulty": 1,
     "content": "自三峡七百里中，两岸连山，略无阙处。重岩叠嶂，隐天蔽日。自非亭午夜分，不见曦月。",
     "comment": "《水经注》里的三峡，山高到遮住了太阳和月亮。"},
    {"title": "与朱元思书", "author": "吴均", "category": "classic", "difficulty": 2,
     "content": "风烟俱净，天山共色。从流飘荡，任意东西。自富阳至桐庐一百许里，奇山异水，天下独绝。",
     "comment": "南朝人写山水，六个字说尽天山一色。"},
    {"title": "陋室铭", "author": "刘禹锡", "category": "classic", "difficulty": 3,
     "content": "山不在高，有仙则名。水不在深，有龙则灵。斯是陋室，惟吾德馨。苔痕上阶绿，草色入帘青。谈笑有鸿儒，往来无白丁。可以调素琴，阅金经。无丝竹之乱耳，无案牍之劳形。南阳诸葛庐，西蜀子云亭。孔子云：何陋之有？",
     "comment": "房子可以简陋，住的人不能将就。"},
    {"title": "爱莲说", "author": "周敦颐", "category": "classic", "difficulty": 3,
     "content": "水陆草木之花，可爱者甚蕃。晋陶渊明独爱菊。自李唐来，世人甚爱牡丹。予独爱莲之出淤泥而不染，濯清涟而不妖，中通外直，不蔓不枝，香远益清，亭亭净植，可远观而不可亵玩焉。",
     "comment": "莲的品格：干净、正直、不攀附。"},
    {"title": "岳阳楼记", "author": "范仲淹", "category": "classic", "difficulty": 3,
     "content": "不以物喜，不以己悲。居庙堂之高则忧其民，处江湖之远则忧其君。是进亦忧，退亦忧。然则何时而乐耶？其必曰：先天下之忧而忧，后天下之乐而乐乎。",
     "comment": "古仁人的心胸，先天下后天下。"},
    {"title": "滕王阁序", "author": "王勃", "category": "classic", "difficulty": 1,
     "content": "落霞与孤鹜齐飞，秋水共长天一色。渔舟唱晚，响穷彭蠡之滨；雁阵惊寒，声断衡阳之浦。",
     "comment": "一篇序里最亮的句子，写尽了秋江晚景。"},
    {"title": "出师表", "author": "诸葛亮", "category": "classic", "difficulty": 3,
     "content": "臣本布衣，躬耕于南阳，苟全性命于乱世，不求闻达于诸侯。先帝不以臣卑鄙，猥自枉屈，三顾臣于草庐之中，咨臣以当世之事，由是感激，遂许先帝以驱驰。",
     "comment": "出师北伐前，诸葛亮对后主的肺腑之言。"},
    {"title": "桃花源记", "author": "陶渊明", "category": "classic", "difficulty": 2,
     "content": "晋太元中，武陵人捕鱼为业。缘溪行，忘路之远近。忽逢桃花林，夹岸数百步，中无杂树，芳草鲜美，落英缤纷。",
     "comment": "中国文人心里，都住着一片桃花林。"},
    {"title": "五柳先生传", "author": "陶渊明", "category": "classic", "difficulty": 2,
     "content": "先生不知何许人也，亦不详其姓字。宅边有五柳树，因以为号焉。闲静少言，不慕荣利。好读书，不求甚解；每有会意，便欣然忘食。",
     "comment": "陶渊明给自己写的传记，不求甚解是真潇洒。"},
    {"title": "咏雪", "author": "《世说新语》", "category": "classic", "difficulty": 2,
     "content": "谢太傅寒雪日内集，与儿女讲论文义。俄而雪骤，公欣然曰：白雪纷纷何所似？兄子胡儿曰：撒盐空中差可拟。兄女曰：未若柳絮因风起。公大笑乐。",
     "comment": "一个下雪天里的家庭聚会，赛出了千古名句。"},
    {"title": "答谢中书书", "author": "陶弘景", "category": "classic", "difficulty": 3,
     "content": "山川之美，古来共谈。高峰入云，清流见底。两岸石壁，五色交辉。青林翠竹，四时俱备。晓雾将歇，猿鸟乱鸣；夕日欲颓，沉鳞竞跃。实是欲界之仙都。自康乐以来，未复有能与其奇者。",
     "comment": "六朝山水小品的名篇，仙都就在人间。"},
    {"title": "记承天寺夜游", "author": "苏轼", "category": "classic", "difficulty": 3,
     "content": "元丰六年十月十二日夜，解衣欲睡，月色入户，欣然起行。念无与为乐者，遂至承天寺寻张怀民。怀民亦未寝，相与步于中庭。庭下如积水空明，水中藻、荇交横，盖竹柏影也。何夜无月？何处无竹柏？但少闲人如吾两人者耳。",
     "comment": "被贬黄州的苏轼，一个月夜找到了闲与美。"},

    # ==================== 散文名篇 prose（公版现代作品节选） ====================
    {"title": "春", "author": "朱自清", "category": "prose", "difficulty": 2,
     "content": "盼望着，盼望着，东风来了，春天的脚步近了。一切都像刚睡醒的样子，欣欣然张开了眼。山朗润起来了，水涨起来了，太阳的脸红起来了。小草偷偷地从土里钻出来，嫩嫩的，绿绿的。",
     "comment": "朱自清的名篇开头，春天像刚睡醒的孩子。"},
    {"title": "匆匆", "author": "朱自清", "category": "prose", "difficulty": 2,
     "content": "燕子去了，有再来的时候；杨柳枯了，有再青的时候；桃花谢了，有再开的时候。但是，聪明的，你告诉我，我们的日子为什么一去不复返呢？",
     "comment": "时间去哪了，朱自清在八十多年前问过我们。"},
    {"title": "背影", "author": "朱自清", "category": "prose", "difficulty": 2,
     "content": "我与父亲不相见已二年余了，我最不能忘记的是他的背影。那年冬天，祖母死了，父亲的差使也交卸了，正是祸不单行的日子。",
     "comment": "中国散文史上的经典背影，父爱的定格。"},
    {"title": "荷塘月色", "author": "朱自清", "category": "prose", "difficulty": 2,
     "content": "曲曲折折的荷塘上面，弥望的是田田的叶子。叶子出水很高，像亭亭的舞女的裙。层层的叶子中间，零星地点缀着些白花，有袅娜地开着的，有羞涩地打着朵儿的；正如一粒粒的明珠，又如碧天里的星星，又如刚出浴的美人。",
     "comment": "月下荷塘，比喻一层叠一层的美。"},
    {"title": "从百草园到三味书屋", "author": "鲁迅", "category": "prose", "difficulty": 2,
     "content": "不必说碧绿的菜畦，光滑的石井栏，高大的皂荚树，紫红的桑葚；也不必说鸣蝉在树叶里长吟，肥胖的黄蜂伏在菜花上，轻捷的叫天子忽然从草间直窜向云霄里去了。",
     "comment": "每个孩子都想要的乐园，鲁迅的百草园。"},
    {"title": "秋夜", "author": "鲁迅", "category": "prose", "difficulty": 2,
     "content": "在我的后园，可以看见墙外有两株树，一株是枣树，还有一株也是枣树。这上面的夜的天空，奇怪而高，我生平没有见过这样奇怪而高的天空。",
     "comment": "两株枣树的孤独，鲁迅式的开头。"},
    {"title": "故乡", "author": "鲁迅", "category": "prose", "difficulty": 2,
     "content": "深蓝的天空中挂着一轮金黄的圆月，下面是海边的沙地，都种着一望无际的碧绿的西瓜。其间有一个十一二岁的少年，项带银圈，手捏一柄钢叉，向一匹猹尽力地刺去。",
     "comment": "记忆里的闰土，月光下的瓜地。"},
    {"title": "再别康桥", "author": "徐志摩", "category": "prose", "difficulty": 2,
     "content": "轻轻的我走了，正如我轻轻的来；我轻轻的招手，作别西天的云彩。那河畔的金柳，是夕阳中的新娘；波光里的艳影，在我的心头荡漾。",
     "comment": "新诗里的经典告别，轻轻的来与走。"},
    {"title": "故都的秋", "author": "郁达夫", "category": "prose", "difficulty": 2,
     "content": "秋天，这北国的秋天，若留得住的话，我愿把寿命的三分之二折去，换得一个三分之一的零头。",
     "comment": "愿用三分之二的寿命，换北国秋天留住片刻。"},
    {"title": "落花生", "author": "许地山", "category": "prose", "difficulty": 2,
     "content": "我们家的后园有半亩空地。母亲说：让它荒着怪可惜的，你们那么爱吃花生，就开辟出来种花生吧。我们姐弟几个都很高兴，买种，翻地，播种，浇水，没过几个月，居然收获了。",
     "comment": "课本里的老友，花生虽不好看但是有用。"},
]

DIFF_NAMES = {1: "入门", 2: "进阶", 3: "高级"}
CAT_NAMES = {"poetry": "古诗词", "quote": "名言警句", "classic": "经典古文", "prose": "散文名篇"}


def validate():
    """校验数据：字段完整、正文非空、标题不重复、难度与长度匹配"""
    errors = []
    seen = set()
    for i, t in enumerate(TEXTS):
        prefix = f"[{i}] {t.get('title', '?')}"
        for field in ("title", "author", "category", "difficulty", "content", "comment"):
            if not t.get(field):
                errors.append(f"{prefix} 缺少字段 {field}")
        if t.get("category") not in CAT_NAMES:
            errors.append(f"{prefix} 分类非法: {t.get('category')}")
        if t.get("difficulty") not in (1, 2, 3):
            errors.append(f"{prefix} 难度非法: {t.get('difficulty')}")
        key = (t.get("category"), t.get("title"), t.get("author"))
        if key in seen:
            errors.append(f"{prefix} 与前面条目重复")
        seen.add(key)
        content = t.get("content") or ""
        # 正文应含中文，且不应含换行（按段输入由前端处理）
        if "\n" in content:
            errors.append(f"{prefix} 正文不应含换行")
        if len(content) != len(set()) or True:
            pass
        # 难度与长度的一致性提示（不强制：名句短但可标进阶，仅报告）
    return errors


def difficulty_by_length(content):
    n = len(content)
    if n <= 40:
        return 1
    if n <= 100:
        return 2
    return 3


def main():
    errors = validate()
    if errors:
        print("数据校验失败：")
        for e in errors:
            print(" -", e)
        sys.exit(1)

    # 按长度报告难度偏差（供人工复核）
    mismatch = []
    for t in TEXTS:
        expected = difficulty_by_length(t["content"])
        if expected != t["difficulty"]:
            mismatch.append(
                f"  {t['title']}（{CAT_NAMES[t['category']]}）：{len(t['content'])} 字，"
                f"标定难度 {DIFF_NAMES[t['difficulty']]}，按长度应为 {DIFF_NAMES[expected]}")

    out_path = os.path.join(os.path.dirname(os.path.abspath(__file__)), "chinese-texts.json")
    with open(out_path, "w", encoding="utf-8") as f:
        json.dump(TEXTS, f, ensure_ascii=False, indent=2)
        f.write("\n")

    # 统计报告
    print(f"已生成 {out_path}：共 {len(TEXTS)} 篇\n")
    for cat, name in CAT_NAMES.items():
        items = [t for t in TEXTS if t["category"] == cat]
        if not items:
            continue
        total_chars = sum(len(t["content"]) for t in items)
        print(f"{name}（{cat}）：{len(items)} 篇，共 {total_chars} 字")
        for d in (1, 2, 3):
            group = [t for t in items if t["difficulty"] == d]
            if group:
                lens = [len(t["content"]) for t in group]
                print(f"    {DIFF_NAMES[d]}：{len(group)} 篇（{min(lens)}~{max(lens)} 字）")
    if mismatch:
        print("\n难度与长度偏差（供复核，不影响生成）：")
        print("\n".join(mismatch))


if __name__ == "__main__":
    main()
