# -*- coding: utf-8 -*-
"""生成 开题报告 / 任务书 / 开题答辩讲稿 三个 Word 文档"""
from docx import Document
from docx.shared import Pt, RGBColor
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.enum.table import WD_TABLE_ALIGNMENT
from docx.oxml.ns import qn
import os

OUT_DIR = r'D:\毕业设计\chain-pharmacy\docs\开题'
os.makedirs(OUT_DIR, exist_ok=True)

TITLE = '基于SpringBoot的连锁药店运营管理系统的设计与实现'


def new_doc():
    doc = Document()
    normal = doc.styles['Normal']
    normal.font.name = 'Times New Roman'
    normal.font.size = Pt(12)
    normal.element.get_or_add_rPr().get_or_add_rFonts().set(qn('w:eastAsia'), '宋体')
    return doc


def set_run(run, east='宋体', size=12, bold=False, color=None):
    run.font.name = 'Times New Roman'
    run.font.size = Pt(size)
    run.font.bold = bold
    if color is not None:
        run.font.color.rgb = color
    rpr = run._element.get_or_add_rPr()
    rpr.get_or_add_rFonts().set(qn('w:eastAsia'), east)


def title(doc, text, size=22):
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    run = p.add_run(text)
    set_run(run, '黑体', size, True, RGBColor(0, 0, 0))
    return p


def heading(doc, text, level=1):
    h = doc.add_heading(text, level=level)
    for run in h.runs:
        run.font.name = 'Times New Roman'
        run.font.bold = True
        run.font.color.rgb = RGBColor(0, 0, 0)
        rpr = run._element.get_or_add_rPr()
        rpr.get_or_add_rFonts().set(qn('w:eastAsia'), '黑体')
        run.font.size = Pt(16 if level == 1 else 14)
    return h


def body(doc, text, indent=True):
    p = doc.add_paragraph()
    p.paragraph_format.first_line_indent = Pt(24) if indent else Pt(0)
    p.paragraph_format.line_spacing = 1.5
    p.paragraph_format.space_after = Pt(6)
    run = p.add_run(text)
    set_run(run, '宋体', 12, False)
    return p


def bullet(doc, text):
    p = doc.add_paragraph()
    p.paragraph_format.left_indent = Pt(24)
    p.paragraph_format.line_spacing = 1.5
    run = p.add_run('• ' + text)
    set_run(run, '宋体', 12, False)
    return p


def set_cell(cell, text, bold=False, size=10.5, center=False):
    cell.text = ''
    p = cell.paragraphs[0]
    if center:
        p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    run = p.add_run(str(text))
    run.font.name = 'Times New Roman'
    run.font.size = Pt(size)
    run.font.bold = bold
    rpr = run._element.get_or_add_rPr()
    rpr.get_or_add_rFonts().set(qn('w:eastAsia'), '宋体')


def add_table(doc, headers, rows, widths=None):
    table = doc.add_table(rows=1, cols=len(headers))
    table.style = 'Table Grid'
    table.alignment = WD_TABLE_ALIGNMENT.CENTER
    for i, h in enumerate(headers):
        set_cell(table.rows[0].cells[i], h, bold=True, center=True)
    for row in rows:
        cells = table.add_row().cells
        for i, v in enumerate(row):
            set_cell(cells[i], v, center=(i == 0))
    return table


def info_line(doc, label, size=14):
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    p.paragraph_format.space_after = Pt(8)
    run = p.add_run(label)
    set_run(run, '宋体', size, False)
    return p


# ==================================================================
# 1. 开题报告
# ==================================================================
doc = new_doc()
title(doc, '本科毕业设计（论文）开题报告', 22)
doc.add_paragraph()
title(doc, TITLE, 16)
doc.add_paragraph()
info_line(doc, '姓    名：＿＿＿＿＿＿＿＿        学    号：＿＿＿＿＿＿＿＿')
info_line(doc, '指导教师：＿＿＿＿＿＿＿＿')
info_line(doc, '学院（系）/ 专业 / 班级：＿＿＿＿＿＿＿＿＿＿＿＿＿＿＿＿')
info_line(doc, '日    期：2026 年    月    日')
doc.add_paragraph()

heading(doc, '一、选题背景与意义', 1)
heading(doc, '1.1 选题背景', 2)
body(doc, '随着“健康中国”战略的深入实施和居民健康意识的不断增强，我国医药零售行业连锁化、规模化程度不断提高，'
     '全国零售药店数量已突破 60 万家。连锁经营在带来统一品牌、规模采购等优势的同时，也带来了更为复杂的多门店'
     '管理难题：各门店药品库存难以统一调配，药品批号与有效期需严格追踪，会员数据跨门店割裂，经营数据难以快速'
     '汇总分析。传统的人工盘点与单机版管理软件已难以满足连锁企业“总部—门店”一体化运营的需要。因此，开发一套'
     '面向连锁药店的运营管理系统，利用信息化手段实现商品、库存、采购、销售、会员与经营数据的统一管理，具有'
     '明确的现实需求。')
heading(doc, '1.2 选题意义', 2)
body(doc, '（1）现实意义：提升连锁药店运营效率、降低管理成本；通过批号效期追踪与库存、近效期预警保障用药安全；'
     '通过对销售、库存、会员等数据的统计可视化辅助经营决策。')
body(doc, '（2）应用价值：系统面向广大中小型连锁药店，功能聚焦、轻量易部署、成本可控，具有较好的推广价值。')
body(doc, '（3）技术价值：综合运用 Spring Boot、MyBatis-Plus、Vue 等主流技术，是对前后端分离开发模式的一次完整工程实践。')

heading(doc, '二、国内外研究现状', 1)
heading(doc, '2.1 国外研究现状', 2)
body(doc, '国外医药零售信息化起步较早，以 Walgreens、CVS 等为代表的连锁药店巨头普遍采用成熟的 ERP 系统和供应链'
     '管理系统，实现了商品、库存、采购、销售、会员的全流程数字化管理，并将药品销售与电子处方、电子健康记录深度'
     '集成，信息化程度较高。')
heading(doc, '2.2 国内研究现状', 2)
body(doc, '国内医药零售信息化在“互联网+医疗健康”政策推动下发展迅速，各大连锁药店纷纷引入 ERP、WMS 等系统，'
     '部分企业还构建了 O2O 平台。但通用型 ERP 功能庞杂、实施成本高、定制周期长；而面向单体药店的轻量软件又缺乏'
     '多门店统一管理和数据统计分析能力。')
heading(doc, '2.3 现状评述', 2)
body(doc, '综上所述，为中小型连锁药店提供一体化、易部署、成本可控的运营管理系统，具有明确的研究空间与现实需求。')

heading(doc, '三、研究目标与主要内容', 1)
heading(doc, '3.1 研究目标', 2)
body(doc, '本课题旨在设计并实现一套基于 SpringBoot 的连锁药店运营管理系统，实现“商品—库存—采购—销售—会员—统计”'
     '的全流程信息化管理，交付可运行的前后端分离系统、数据库脚本与论文。')
heading(doc, '3.2 主要研究内容', 2)
bullet(doc, '需求分析：调研连锁药店运营业务流程，明确功能需求与非功能需求，划分用户角色与权限；')
bullet(doc, '系统设计：完成总体架构设计、功能模块划分与数据库设计，建立规范的表结构与接口规范；')
bullet(doc, '系统实现：基于 Spring Boot、MyBatis-Plus、MySQL、Vue 等主流技术完成前后端编码实现；')
bullet(doc, '系统测试：设计测试用例进行功能测试，验证系统正确性与可用性。')

heading(doc, '四、拟采用的技术方案与技术路线', 1)
heading(doc, '4.1 技术选型', 2)
bullet(doc, '后端：Spring Boot 3.5 + MyBatis-Plus + MySQL 8.0，采用分层架构；')
bullet(doc, '认证与权限：JWT 无状态认证 + RBAC 基于角色的访问控制；')
bullet(doc, '前端：Vue 3 + Element Plus + Pinia + Vite，使用 ECharts 进行数据可视化；')
bullet(doc, '架构模式：前后端分离（B/S），RESTful 接口，关键业务采用事务控制。')
heading(doc, '4.2 系统总体架构', 2)
body(doc, '系统采用前后端分离的分层架构，自上而下分为表现层（Vue）、接口层（Controller）、业务逻辑层（Service）、'
     '数据访问层（Mapper）与数据存储（MySQL），前后端通过 JSON 交互，跨域由后端统一配置。')
heading(doc, '4.3 功能模块划分', 2)
body(doc, '系统划分为七大功能模块：系统管理（用户/角色/门店/菜单/参数/日志/备份）、药品管理（分类/档案/供应商）、'
     '库存管理（库存查询/采购管理/采购计划/药品出库）、配送管理（库存调拨/配送出库/收货确认）、'
     '财务管理（收付款管理/销售对账/财务报表）、销售管理（收银/记录/会员/优惠活动）与数据看板。')
heading(doc, '4.4 数据库设计概要', 2)
body(doc, '系统共设计 24 张数据表，包括用户、角色、菜单、角色-菜单、门店、药品分类、供应商、药品、库存、入库记录、'
     '采购单/明细、销售单/明细、会员、积分流水、采购计划/明细、药品出库、配送调拨单、收付款记录、会员活动、系统参数、'
     '操作日志；关键业务（采购入库、调拨出库与收货、销售扣减库存）采用事务控制保证数据一致性。')

heading(doc, '五、进度安排', 1)
add_table(doc, ['阶段', '时间', '主要内容'], [
    ['需求分析', '第 1—3 周', '业务流程调研、需求与可行性分析、完成开题'],
    ['系统设计', '第 4—6 周', '总体架构、功能模块、数据库设计'],
    ['系统实现', '第 7—12 周', '前后端编码、联调与集成'],
    ['系统测试', '第 13—14 周', '功能测试、缺陷修复'],
    ['论文撰写', '第 15—18 周', '论文撰写与修改、答辩准备'],
])
doc.add_paragraph()

heading(doc, '六、预期成果', 1)
bullet(doc, '可运行的连锁药店运营管理系统（前后端分离）；')
bullet(doc, '数据库设计文档与建库脚本（24 张表及示例数据）；')
bullet(doc, '毕业论文一篇；')
bullet(doc, '系统具备演示条件，可现场演示核心业务流程。')

heading(doc, '参考文献', 1)
refs = [
    '[1] Craig Walls. Spring Boot in Action[M]. Manning Publications, 2016.',
    '[2] 杨开振. 深入浅出MyBatis技术原理与实战[M]. 北京: 电子工业出版社, 2016.',
    '[3] 尤雨溪. Vue.js设计与实现[M]. 北京: 人民邮电出版社, 2022.',
    '[4] 王珊, 萨师煊. 数据库系统概论(第5版)[M]. 北京: 高等教育出版社, 2014.',
    '[5] Spring Boot官方文档[EB/OL]. https://spring.io/projects/spring-boot.',
    '[6] MyBatis-Plus官方文档[EB/OL]. https://baomidou.com/.',
    '[7] Element Plus官方文档[EB/OL]. https://element-plus.org/.',
    '[8] Jones M, Bradley J, Sakimura N. JSON Web Token (JWT): RFC 7519[S]. IETF, 2015.',
]
for r in refs:
    p = doc.add_paragraph()
    p.paragraph_format.line_spacing = 1.5
    run = p.add_run(r)
    set_run(run, '宋体', 12, False)

heading(doc, '指导教师意见', 1)
for _ in range(4):
    doc.add_paragraph()
p = doc.add_paragraph()
p.alignment = WD_ALIGN_PARAGRAPH.RIGHT
run = p.add_run('指导教师签名：＿＿＿＿＿＿      年    月    日')
set_run(run, '宋体', 12, False)

doc.save(os.path.join(OUT_DIR, '开题报告.docx'))
print('saved 开题报告.docx')

# ==================================================================
# 2. 任务书
# ==================================================================
doc = new_doc()
title(doc, '毕业设计（论文）任务书', 22)
doc.add_paragraph()
title(doc, TITLE, 15)
doc.add_paragraph()
add_table(doc, ['姓 名', '＿＿＿＿＿＿', '学 号', '＿＿＿＿＿＿'], [
    ['专业班级', '＿＿＿＿＿＿＿＿＿＿', '指导教师', '＿＿＿＿＿＿'],
])
doc.add_paragraph()

heading(doc, '一、课题的目的与意义', 1)
body(doc, '针对连锁药店多门店统一管理难、药品效期管理压力大、会员数据割裂等问题，设计并实现一套基于 SpringBoot 的'
     '连锁药店运营管理系统，实现商品、库存、采购、销售、会员与经营统计的一体化管理，提升运营效率、保障用药安全、'
     '辅助经营决策，并综合训练学生的系统分析、设计与开发能力。')

heading(doc, '二、课题的任务与要求', 1)
heading(doc, '2.1 功能要求', 2)
bullet(doc, '系统管理：用户、角色（RBAC）、门店、菜单、系统参数、操作日志、数据备份与恢复；')
bullet(doc, '药品管理：药品分类、药品档案、供应商管理；')
bullet(doc, '库存管理：库存查询、库存预警、近效期标识、采购计划、药品出库；')
bullet(doc, '采购入库：采购单的新建、审核、入库与取消；')
bullet(doc, '配送管理：库存调拨、配送计划、配送出库、收货确认；')
bullet(doc, '财务管理：采购付款、销售收款、销售对账、财务报表与统计；')
bullet(doc, '销售管理：门店 POS 收银、库存扣减、会员积分、优惠活动；')
bullet(doc, '会员管理：会员档案与积分明细；')
bullet(doc, '数据看板：销售趋势、分类占比、门店对比、热销排行等统计可视化。')
heading(doc, '2.2 技术要求', 2)
bullet(doc, '后端采用 Spring Boot 3.5 + MyBatis-Plus + MySQL 8.0；')
bullet(doc, '前端采用 Vue 3 + Element Plus，前后端分离；')
bullet(doc, '采用 JWT 认证与 RBAC 权限模型；关键业务采用事务控制。')
heading(doc, '2.3 文档要求', 2)
bullet(doc, '提交可运行的系统源代码、数据库脚本；')
bullet(doc, '撰写并提交毕业论文（设计文档）。')

heading(doc, '三、主要技术指标（成果形式）', 1)
bullet(doc, '可运行的连锁药店运营管理系统一套；')
bullet(doc, '数据库设计文档与建库脚本；')
bullet(doc, '毕业论文一篇。')

heading(doc, '四、进度安排', 1)
add_table(doc, ['阶段', '起止时间', '工作内容'], [
    ['需求分析', '第 1—3 周', '调研、需求与可行性分析'],
    ['系统设计', '第 4—6 周', '架构、功能模块、数据库设计'],
    ['系统实现', '第 7—12 周', '前后端编码、联调'],
    ['系统测试', '第 13—14 周', '功能测试、缺陷修复'],
    ['论文撰写', '第 15—18 周', '论文撰写与修改、答辩准备'],
])
doc.add_paragraph()

heading(doc, '五、主要参考文献', 1)
for r in refs[:6]:
    p = doc.add_paragraph()
    p.paragraph_format.line_spacing = 1.5
    run = p.add_run(r)
    set_run(run, '宋体', 12, False)

doc.add_paragraph()
p = doc.add_paragraph(); p.paragraph_format.space_before = Pt(18)
run = p.add_run('指导教师（签字）：＿＿＿＿＿＿        年    月    日')
set_run(run, '宋体', 12, False)
p = doc.add_paragraph()
run = p.add_run('学    生（签字）：＿＿＿＿＿＿        年    月    日')
set_run(run, '宋体', 12, False)

doc.save(os.path.join(OUT_DIR, '任务书.docx'))
print('saved 任务书.docx')

# ==================================================================
# 3. 开题答辩讲稿
# ==================================================================
doc = new_doc()
title(doc, '开题答辩讲稿与演示要点', 22)
doc.add_paragraph()
title(doc, TITLE, 14)
doc.add_paragraph()
heading(doc, '使用说明', 1)
bullet(doc, '全程建议控制在 5—8 分钟，语速适中；')
bullet(doc, '演示环节现场打开系统（http://localhost:3000），登录账号 admin / admin123；')
bullet(doc, '每页讲稿与 PPT 一一对应，[] 内为演示/操作提示。')

heading(doc, '逐页讲稿', 1)

pages = [
    ('第 1 页 · 封面',
     '各位老师好，我是 XX，我的毕业设计题目是《基于SpringBoot的连锁药店运营管理系统的设计与实现》，指导教师是 XX 老师。'
     '下面我从选题背景、研究现状、研究内容、技术方案、系统设计、进度安排和预期成果几个方面进行汇报。'),
    ('第 2 页 · 目录',
     '我的汇报分为八个部分，分别是：选题背景与意义、国内外研究现状、研究内容与目标、技术方案与技术路线、'
     '系统功能设计、数据库设计、进度安排和预期成果。'),
    ('第 3 页 · 选题背景',
     '当前医药零售行业连锁化、规模化程度不断提高，全国零售药店已突破 60 万家。连锁经营在带来规模优势的同时，'
     '也带来多门店统一管理难题：库存难统一、批号效期难追踪、会员数据割裂、经营数据难汇总，传统人工和单店软件已无法满足需求。'),
    ('第 4 页 · 选题意义',
     '本课题的意义体现在三个层面：现实上提升效率、保障用药安全、辅助决策；应用上面向中小连锁、轻量可控；'
     '技术上是对主流前后端分离技术的一次完整实践。'),
    ('第 5 页 · 国内外研究现状',
     '国外连锁巨头已普遍采用成熟 ERP 并与电子处方深度集成；国内 ERP、WMS 发展快，但通用 ERP 笨重昂贵、单店软件缺乏多门店能力。'
     '因此为中小连锁提供一体化、易部署、成本可控的系统是切入点。'),
    ('第 6 页 · 研究内容与目标',
     '研究内容包括需求分析、系统设计、系统实现和系统测试四块；目标是实现“商品—库存—采购—销售—会员—统计”全流程信息化管理，'
     '交付可运行系统、数据库脚本和论文。'),
    ('第 7 页 · 技术方案',
     '后端采用 Spring Boot 3.5、MyBatis-Plus 和 MySQL 8.0；认证采用 JWT，权限采用 RBAC；'
     '前端采用 Vue 3、Element Plus、Pinia 和 ECharts，前后端分离，关键业务用事务保证一致性。'),
    ('第 8 页 · 技术路线（架构）',
     '系统采用分层架构：表现层、接口层、业务逻辑层、数据访问层、数据存储，前后端通过 HTTP/JSON 交互、JWT 鉴权。'),
    ('第 9 页 · 功能设计',
     '系统划分为七大模块：系统管理、药品管理、库存管理、配送管理、财务管理、销售管理和数据看板。'),
    ('第 10 页 · 数据库设计',
     '共设计 24 张表，核心关系包括门店与库存、药品与库存、采购单与明细、销售单与明细、角色与菜单等；'
     '采购入库、调拨出库与收货、销售扣减库存均采用事务控制。'),
    ('第 11 页 · 进度安排',
     '进度分为需求分析、系统设计、系统实现、系统测试和论文撰写五个阶段，共约 18 周。'),
    ('第 12 页 · 预期成果',
     '预期成果包括可运行的系统、数据库脚本和毕业论文，系统已具备演示条件。[此处可现场演示登录、看板、库存、POS 收银等]'),
    ('第 13 页 · 结束页',
     '以上就是我的汇报，恳请各位老师批评指正，谢谢！'),
]
for t, c in pages:
    heading(doc, t, 2)
    body(doc, c)

heading(doc, '演示路线建议', 1)
bullet(doc, '登录 → 首页数据看板 → 药品档案 → 库存查询 → 采购计划/采购入库 → 药品出库 → 库存调拨 → 财务对账 → 销售收银 → 会员积分；')
bullet(doc, '每个页面停留 20—30 秒即可，重点演示能体现系统价值的环节（库存预警、采购入库、POS 收银、数据看板）。')

heading(doc, '常见提问与应答参考', 1)
qa = [
    ('Q1：为什么选择这套技术栈？',
     '这些都是目前主流、成熟、社区活跃的技术：Spring Boot 开箱即用、MyBatis-Plus 简化数据层、Vue 生态完善，'
     '前后端分离利于并行开发与维护，适合中小型管理系统。'),
    ('Q2：如何保证库存扣减与采购入库的数据一致性？',
     '采用数据库事务（@Transactional），采购入库逐条写入库存与入库记录，销售扣减按“先到期先出”逐批扣减，'
     '任一步失败整体回滚。'),
    ('Q3：权限是怎么实现的？',
     '采用 RBAC：用户-角色-菜单三层关联，后端用 JWT 保存身份信息，拦截器校验令牌，并通过 @RequireRole 注解做接口级角色校验。'),
    ('Q4：数据库为什么设计 24 张表？',
     '按业务实体合理拆分，符合第三范式；库存按“门店+药品+批号”建模以支持多门店与效期管理；'
     '新增配送、财务、采购计划等表覆盖完整业务；关联关系清晰。'),
    ('Q5：系统的难点或亮点是什么？',
     '多门店库存按批号管理、近效期/库存预警、采购入库与销售扣库存的事务一致性、基于 ECharts 的经营数据看板。'),
    ('Q6：后续还可以如何完善？',
     '可引入药品电子监管码扫码、医保对接、线上商城、采购计划智能预测、操作日志审计，以及密码加密算法升级（BCrypt）等。'),
]
for q, a in qa:
    p = doc.add_paragraph()
    p.paragraph_format.line_spacing = 1.4
    r = p.add_run(q)
    set_run(r, '黑体', 12, True)
    p2 = doc.add_paragraph()
    p2.paragraph_format.line_spacing = 1.4
    p2.paragraph_format.first_line_indent = Pt(24)
    r2 = p2.add_run(a)
    set_run(r2, '宋体', 12, False)

doc.save(os.path.join(OUT_DIR, '开题答辩讲稿.docx'))
print('saved 开题答辩讲稿.docx')
