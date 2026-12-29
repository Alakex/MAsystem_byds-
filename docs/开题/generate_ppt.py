# -*- coding: utf-8 -*-
"""生成开题答辩PPT"""
from pptx import Presentation
from pptx.util import Inches, Pt
from pptx.dml.color import RGBColor
from pptx.enum.text import PP_ALIGN, MSO_ANCHOR
from pptx.enum.shapes import MSO_SHAPE
from pptx.oxml.ns import qn

ACCENT = RGBColor(0x1F, 0x6F, 0xEB)   # 主蓝
DARK = RGBColor(0x14, 0x3A, 0x7A)      # 深蓝(标题栏)
GRAY = RGBColor(0x59, 0x59, 0x59)
BODY = RGBColor(0x33, 0x33, 0x33)
LIGHT = RGBColor(0xEE, 0xF3, 0xFD)     # 浅蓝底
WHITE = RGBColor(0xFF, 0xFF, 0xFF)

FONT = '微软雅黑'

prs = Presentation()
prs.slide_width = Inches(13.333)
prs.slide_height = Inches(7.5)
BLANK = prs.slide_layouts[6]


def set_run(run, text=None, size=18, bold=False, color=BODY, font=FONT):
    if text is not None:
        run.text = text
    run.font.size = Pt(size)
    run.font.bold = bold
    run.font.color.rgb = color
    run.font.name = font
    rPr = run._r.get_or_add_rPr()
    ea = rPr.find(qn('a:ea'))
    if ea is None:
        ea = rPr.makeelement(qn('a:ea'), {})
        rPr.append(ea)
    ea.set('typeface', font)


def add_box(slide, x, y, w, h):
    tb = slide.shapes.add_textbox(Inches(x), Inches(y), Inches(w), Inches(h))
    tf = tb.text_frame
    tf.word_wrap = True
    return tf


def add_rect(slide, x, y, w, h, color, line=False):
    shp = slide.shapes.add_shape(MSO_SHAPE.RECTANGLE, Inches(x), Inches(y), Inches(w), Inches(h))
    shp.fill.solid()
    shp.fill.fore_color.rgb = color
    if line:
        shp.line.color.rgb = ACCENT
        shp.line.width = Pt(1)
    else:
        shp.line.fill.background()
    shp.shadow.inherit = False
    return shp


def title_bar(slide, title):
    add_rect(slide, 0, 0, 13.333, 0.92, DARK)
    add_rect(slide, 0, 0.92, 13.333, 0.06, ACCENT)
    tf = add_box(slide, 0.55, 0.13, 12.3, 0.7)
    tf.vertical_anchor = MSO_ANCHOR.MIDDLE
    set_run(tf.paragraphs[0].add_run(), title, 26, True, WHITE)


def bullet(slide, x, y, w, h, items, size=18, gap=10, color=BODY, bold_first=False):
    tf = add_box(slide, x, y, w, h)
    for i, it in enumerate(items):
        p = tf.paragraphs[0] if i == 0 else tf.add_paragraph()
        p.space_after = Pt(gap)
        p.line_spacing = 1.15
        if isinstance(it, tuple):
            # (主标题, [子项]) —— 分组
            r = p.add_run()
            set_run(r, '▎' + it[0], size, True, ACCENT)
            for sub in it[1]:
                sp = tf.add_paragraph()
                sp.space_after = Pt(4)
                sp.level = 1
                sr = sp.add_run()
                set_run(sr, '• ' + sub, size - 2, False, color)
        else:
            r = p.add_run()
            set_run(r, '▪ ' + it, size, bold_first and i == 0, color)
    return tf


# ===================== 1 封面 =====================
s = prs.slides.add_slide(BLANK)
add_rect(s, 0, 0, 13.333, 7.5, DARK)
add_rect(s, 0, 0, 13.333, 0.18, ACCENT)
add_rect(s, 0, 7.32, 13.333, 0.18, ACCENT)
tf = add_box(s, 0.8, 1.7, 11.7, 1.6)
tf.vertical_anchor = MSO_ANCHOR.MIDDLE
set_run(tf.paragraphs[0].add_run(), '基于 SpringBoot 的连锁药店运营管理系统', 40, True, WHITE)
p = tf.add_paragraph()
set_run(p.add_run(), '的设计与实现', 40, True, WHITE)
tf2 = add_box(s, 0.8, 3.35, 11.7, 0.6)
set_run(tf2.paragraphs[0].add_run(),
        'Design and Implementation of Chain Pharmacy Operation Management System Based on SpringBoot',
        15, False, RGBColor(0xB9, 0xC8, 0xE8))
tf3 = add_box(s, 1.6, 4.5, 10.1, 2.2)
for i, line in enumerate(['姓    名：＿＿＿＿＿＿＿＿', '学    号：＿＿＿＿＿＿＿＿',
                          '指导教师：＿＿＿＿＿＿＿＿', '学院/专业/班级：＿＿＿＿＿＿＿＿']):
    pp = tf3.paragraphs[0] if i == 0 else tf3.add_paragraph()
    pp.space_after = Pt(12)
    set_run(pp.add_run(), line, 18, False, WHITE)
tf4 = add_box(s, 1.6, 6.7, 10.1, 0.5)
set_run(tf4.paragraphs[0].add_run(), '2026 年    月    日', 16, False, RGBColor(0xB9, 0xC8, 0xE8))

# ===================== 2 目录 =====================
s = prs.slides.add_slide(BLANK)
title_bar(s, '目  录')
toc = ['选题背景与意义', '国内外研究现状', '研究内容与目标', '技术方案与技术路线',
       '系统功能设计', '数据库设计', '进度安排', '预期成果']
for i, t in enumerate(toc):
    col = i // 4
    row = i % 4
    x = 0.9 + col * 6.3
    y = 1.5 + row * 1.35
    add_rect(s, x, y, 5.6, 1.0, LIGHT)
    add_rect(s, x, y, 0.12, 1.0, ACCENT)
    tf = add_box(s, x + 0.45, y, 5.1, 1.0)
    tf.vertical_anchor = MSO_ANCHOR.MIDDLE
    set_run(tf.paragraphs[0].add_run(), f'{i+1:02d}  {t}', 20, True, DARK)

# ===================== 3 选题背景 =====================
s = prs.slides.add_slide(BLANK)
title_bar(s, '一、选题背景')
bullet(s, 0.9, 1.5, 11.6, 5.3, [
    '医药零售行业连锁化、规模化程度不断提高，全国零售药店数量已突破 60 万家',
    '连锁经营带来多门店统一管理难题：',
    ('核心痛点', [
        '各门店药品库存难以统一调配与监控',
        '药品批号、有效期需严格追踪，人工管理易出错',
        '会员数据跨门店割裂，营销难以联动',
        '经营数据分散，难以快速汇总分析',
    ]),
    '传统人工盘点与单店版软件无法满足“总部—门店”一体化运营需求',
], 20, gap=12)

# ===================== 4 选题意义 =====================
s = prs.slides.add_slide(BLANK)
title_bar(s, '二、选题意义')
bullet(s, 0.9, 1.6, 11.6, 5.0, [
    ('现实意义', ['提升连锁药店运营效率，降低管理成本', '保障用药安全：批号效期追踪、库存与近效期预警', '数据驱动经营决策：销售、库存、会员数据可视化']),
    ('应用价值', ['面向中小型连锁药店，轻量、可定制、部署简单、成本可控']),
    ('技术价值', ['综合运用 Spring Boot、MyBatis-Plus、Vue 等主流技术，具备工程实践意义']),
], 20, gap=16)

# ===================== 5 国内外研究现状 =====================
s = prs.slides.add_slide(BLANK)
title_bar(s, '三、国内外研究现状')
bullet(s, 0.9, 1.5, 11.6, 5.4, [
    ('国外', ['Walgreens、CVS 等连锁巨头普遍采用成熟 ERP 与供应链管理系统', '与电子处方、电子健康记录深度集成，信息化程度高']),
    ('国内', ['ERP、WMS、O2O 平台发展迅速', '通用 ERP 功能庞杂、实施成本高；单店软件缺乏多门店统一与数据统计能力']),
    ('切入点', ['为中小型连锁药店提供一体化、易部署、成本可控的运营管理系统']),
], 20, gap=14)

# ===================== 6 研究内容与目标 =====================
s = prs.slides.add_slide(BLANK)
title_bar(s, '四、研究内容与目标')
tf = add_box(s, 0.9, 1.3, 5.5, 5.4)
set_run(tf.paragraphs[0].add_run(), '研究内容', 22, True, DARK)
for t in ['需求分析：调研运营业务流程，明确功能与非功能需求',
          '系统设计：总体架构、功能模块与数据库设计',
          '系统实现：基于主流技术完成前后端开发',
          '系统测试：功能测试验证正确性与可用性']:
    p = tf.add_paragraph(); p.space_after = Pt(14); p.line_spacing = 1.2
    set_run(p.add_run(), '• ' + t, 17, False, BODY)
add_rect(s, 6.7, 1.3, 0.03, 5.4, RGBColor(0xDD, 0xDD, 0xDD))
tf2 = add_box(s, 7.1, 1.3, 5.5, 5.4)
set_run(tf2.paragraphs[0].add_run(), '研究目标', 22, True, DARK)
for t in ['实现“商品—库存—采购—销售—会员—统计”全流程信息化管理',
          '交付可运行的前后端系统、数据库脚本与论文',
          '系统具备现场演示条件']:
    p = tf2.add_paragraph(); p.space_after = Pt(14); p.line_spacing = 1.2
    set_run(p.add_run(), '• ' + t, 17, False, BODY)

# ===================== 7 技术方案 =====================
s = prs.slides.add_slide(BLANK)
title_bar(s, '五、技术方案')
bullet(s, 0.9, 1.5, 11.6, 5.3, [
    '后端：Spring Boot 3.5 + MyBatis-Plus + MySQL 8.0（分层架构）',
    '认证与权限：JWT 无状态认证 + RBAC 基于角色的访问控制',
    '前端：Vue 3 + Element Plus + Pinia + Vite + ECharts 可视化',
    '架构模式：前后端分离（B/S），RESTful 接口，事务保障数据一致性',
], 20, gap=16)

# ===================== 8 技术路线/架构 =====================
s = prs.slides.add_slide(BLANK)
title_bar(s, '六、技术路线（系统架构）')
layers = [
    ('表现层  View', 'Vue 3 + Element Plus + ECharts + Pinia + Axios', RGBColor(0xE8, 0xF0, 0xFD)),
    ('接口层  Controller', 'RESTful 接口 + JWT 拦截器 + 角色校验', RGBColor(0xDC, 0xE9, 0xFC)),
    ('业务逻辑层  Service', '登录认证 / 采购入库 / 库存扣减 / 积分累计 / 报表统计', RGBColor(0xCF, 0xE2, 0xFB)),
    ('数据访问层  Mapper', 'MyBatis-Plus BaseMapper + 自定义 SQL', RGBColor(0xC2, 0xDB, 0xF9)),
    ('数据存储  MySQL 8.0', '24 张数据表', RGBColor(0xD7, 0xF0, 0xE2)),
]
y = 1.35
for name, desc, color in layers:
    add_rect(s, 1.6, y, 10.1, 0.85, color, line=True)
    tf = add_box(s, 1.9, y + 0.05, 3.4, 0.75)
    tf.vertical_anchor = MSO_ANCHOR.MIDDLE
    set_run(tf.paragraphs[0].add_run(), name, 16, True, DARK)
    tf2 = add_box(s, 5.4, y + 0.05, 6.2, 0.75)
    tf2.vertical_anchor = MSO_ANCHOR.MIDDLE
    set_run(tf2.paragraphs[0].add_run(), desc, 14, False, GRAY)
    if name.startswith('数据存储'):
        break
    # 箭头
    tf3 = add_box(s, 6.3, y + 0.82, 1.0, 0.28)
    set_run(tf3.paragraphs[0].add_run(), '▼', 12, False, ACCENT)
    y += 1.15
tf4 = add_box(s, 1.6, 0.85, 10.1, 0.4)
set_run(tf4.paragraphs[0].add_run(), 'HTTP / JSON（前后端分离，JWT 鉴权）', 13, False, GRAY)

# ===================== 9 功能设计 =====================
s = prs.slides.add_slide(BLANK)
title_bar(s, '七、系统功能设计')
mods = [
    ('系统管理', '用户 / 角色(RBAC) / 门店 / 菜单 / 参数 / 日志 / 备份'),
    ('药品管理', '药品分类 / 药品档案 / 供应商'),
    ('库存管理', '库存查询 / 采购管理 / 采购计划 / 药品出库 / 入库记录'),
    ('配送管理', '库存调拨 / 配送计划 / 配送出库 / 收货确认'),
    ('财务管理', '收付款管理 / 销售对账 / 财务报表'),
    ('销售管理', 'POS 收银 / 销售记录 / 会员管理 / 优惠活动'),
    ('数据看板', '销售趋势 / 分类占比 / 门店对比 / 热销排行'),
]
for i, (name, desc) in enumerate(mods):
    col = i % 2
    row = i // 2
    x = 0.9 + col * 6.2
    y = 1.35 + row * 1.18
    add_rect(s, x, y, 5.7, 1.0, LIGHT)
    add_rect(s, x, y, 0.12, 1.0, ACCENT)
    tf = add_box(s, x + 0.4, y + 0.12, 5.2, 0.8)
    set_run(tf.paragraphs[0].add_run(), name, 17, True, DARK)
    p = tf.add_paragraph()
    set_run(p.add_run(), desc, 13, False, GRAY)

# ===================== 10 数据库设计 =====================
s = prs.slides.add_slide(BLANK)
title_bar(s, '八、数据库设计')
bullet(s, 0.9, 1.4, 11.6, 5.3, [
    '共设计 24 张数据表：涵盖用户权限、门店、药品、库存、采购、配送、财务、会员、系统参数与操作日志等业务',
    ('关键关系', [
        '门店 1—N 库存；药品 1—N 库存（按批号）',
        '采购单 1—N 采购明细；销售单 1—N 销售明细',
        '角色 N—M 菜单（通过角色-菜单关联表）',
    ]),
    '关键业务采用事务控制：采购入库、调拨出库/收货、销售扣减库存',
], 19, gap=12)

# ===================== 11 进度安排 =====================
s = prs.slides.add_slide(BLANK)
title_bar(s, '九、进度安排')
rows, cols = 6, 3
tbl_shape = s.shapes.add_table(rows, cols, Inches(0.9), Inches(1.4), Inches(11.5), Inches(5.2))
table = tbl_shape.table
table.columns[0].width = Inches(2.4)
table.columns[1].width = Inches(2.4)
table.columns[2].width = Inches(6.7)
data = [
    ('阶段', '时间', '主要内容'),
    ('需求分析', '第 1—3 周', '业务流程调研、需求与可行性分析、完成开题'),
    ('系统设计', '第 4—6 周', '总体架构、功能模块、数据库设计'),
    ('系统实现', '第 7—12 周', '前后端编码、联调与集成'),
    ('系统测试', '第 13—14 周', '功能测试、缺陷修复'),
    ('论文撰写', '第 15—18 周', '论文撰写与修改、答辩准备'),
]
for r in range(rows):
    for c in range(cols):
        cell = table.cell(r, c)
        cell.text = ''
        p = cell.text_frame.paragraphs[0]
        run = p.add_run()
        head = (r == 0)
        set_run(run, data[r][c], 16 if not head else 16, head, WHITE if head else BODY)
        cell.vertical_anchor = MSO_ANCHOR.MIDDLE
        if head:
            cell.fill.solid(); cell.fill.fore_color.rgb = DARK
        else:
            cell.fill.solid(); cell.fill.fore_color.rgb = WHITE if r % 2 else LIGHT

# ===================== 12 预期成果 =====================
s = prs.slides.add_slide(BLANK)
title_bar(s, '十、预期成果')
bullet(s, 0.9, 1.6, 11.6, 5.0, [
    '可运行的连锁药店运营管理系统（前后端分离）',
    '数据库设计文档与建库脚本（24 张表 + 示例数据）',
    '毕业论文一篇',
    '系统已具备演示条件，可现场演示核心业务流程',
], 22, gap=20)

# ===================== 13 结束页 =====================
s = prs.slides.add_slide(BLANK)
add_rect(s, 0, 0, 13.333, 7.5, DARK)
add_rect(s, 0, 3.35, 13.333, 0.06, ACCENT)
tf = add_box(s, 0.8, 2.5, 11.7, 1.0)
tf.paragraphs[0].alignment = PP_ALIGN.CENTER
set_run(tf.paragraphs[0].add_run(), '恳请各位老师批评指正', 36, True, WHITE)
tf2 = add_box(s, 0.8, 3.7, 11.7, 0.8)
tf2.paragraphs[0].alignment = PP_ALIGN.CENTER
set_run(tf2.paragraphs[0].add_run(), '谢  谢', 28, False, RGBColor(0xB9, 0xC8, 0xE8))

out = r'D:\毕业设计\chain-pharmacy\docs\开题\开题答辩PPT.pptx'
import os
os.makedirs(os.path.dirname(out), exist_ok=True)
prs.save(out)
print('saved:', out, 'slides=', len(prs.slides._sldIdLst))
