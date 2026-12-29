# -*- coding: utf-8 -*-
"""用Pillow生成系统架构图与E-R图"""
from PIL import Image, ImageDraw, ImageFont
import os

BASE = r'D:\毕业设计\chain-pharmacy\docs'
FONT = r'C:\Windows\Fonts\simhei.ttf'


def load_font(size):
    return ImageFont.truetype(FONT, size)


def text_size(draw, text, font):
    bbox = draw.textbbox((0, 0), text, font=font)
    return bbox[2] - bbox[0], bbox[3] - bbox[1]


def center_text(draw, cx, cy, text, font, fill):
    w, h = text_size(draw, text, font)
    draw.text((cx - w / 2, cy - h / 2), text, font=font, fill=fill)


def rbox(draw, x, y, w, h, text, fill, outline, font, tcolor='#1a1a1a'):
    draw.rounded_rectangle([x, y, x + w, y + h], radius=12, fill=fill, outline=outline, width=3)
    center_text(draw, x + w / 2, y + h / 2, text, font, tcolor)


def arrow(draw, x1, y1, x2, y2, color='#555555'):
    draw.line([(x1, y1), (x2, y2)], fill=color, width=3)
    # 箭头三角
    import math
    ang = math.atan2(y2 - y1, x2 - x1)
    L = 14
    p1 = (x2 - L * math.cos(ang - 0.4), y2 - L * math.sin(ang - 0.4))
    p2 = (x2 - L * math.cos(ang + 0.4), y2 - L * math.sin(ang + 0.4))
    draw.polygon([(x2, y2), p1, p2], fill=color)


# ================= 系统架构图 =================
W, H = 1500, 920
img = Image.new('RGB', (W, H), 'white')
d = ImageDraw.Draw(img)
title_f = load_font(34)
box_f = load_font(24)
small_f = load_font(20)

center_text(d, W / 2, 45, '图4-1  系统总体架构图', title_f, '#1a1a1a')

x0, x1 = 180, 1320
bw = x1 - x0

# 前端
rbox(d, x0, 100, bw, 90, '表现层 View（Vue 3 + Element Plus + ECharts + Pinia + Axios）',
     '#FDEBD0', '#E67E22', box_f)
# 后端三层
rbox(d, x0, 320, bw, 80, '接口层 Controller（RESTful 接口 + JWT 拦截器 + 角色校验）', '#EAF2FB', '#2F6FBF', box_f)
rbox(d, x0, 440, bw, 80, '业务逻辑层 Service（登录认证、采购入库、库存扣减、积分累计、报表统计）', '#EAF2FB', '#2F6FBF', box_f)
rbox(d, x0, 560, bw, 80, '数据访问层 Mapper（MyBatis-Plus BaseMapper + 自定义 SQL）', '#EAF2FB', '#2F6FBF', box_f)
# 数据库
rbox(d, x0, 700, bw, 90, '数据存储  MySQL 8.0（24 张数据表）', '#D5F5E3', '#27AE60', box_f)

# 前后端分隔虚线
for px in range(180, 1321, 24):
    d.line([(px, 245), (px + 12, 245)], fill='#aaaaaa', width=2)
center_text(d, W / 2, 275, 'HTTP / JSON（前后端分离，Axios 请求，JWT 令牌鉴权）', small_f, '#888888')

# 箭头
cx = W / 2
arrow(d, cx, 190, cx, 320)
arrow(d, cx, 400, cx, 440)
arrow(d, cx, 520, cx, 560)
arrow(d, cx, 640, cx, 700)

img.save(os.path.join(BASE, 'architecture.png'), dpi=(150, 150))
print('architecture.png saved')


# ================= E-R图 =================
W, H = 1700, 1080
img = Image.new('RGB', (W, H), 'white')
d = ImageDraw.Draw(img)
title_f = load_font(34)
name_f = load_font(24)
attr_f = load_font(18)
card_f = load_font(22)

center_text(d, W / 2, 40, '图4-2  系统主要实体关系（E-R）图', title_f, '#1a1a1a')

entities = [
    # (x, y, w, h, 标题, 属性列表)
    (40, 150, 300, 190, '角色', ['角色ID', '角色名称', '角色标识']),
    (500, 150, 300, 190, '菜单', ['菜单ID', '菜单名称', '权限标识']),
    (960, 150, 300, 190, '药品分类', ['分类ID', '分类名称']),
    (1360, 150, 320, 190, '药品', ['药品ID', '药品编码', '药品名称']),
    (40, 470, 300, 190, '用户', ['用户ID', '用户名', '密码']),
    (500, 470, 300, 190, '门店', ['门店ID', '门店名称', '门店编码']),
    (960, 470, 300, 190, '供应商', ['供应商ID', '供应商名称']),
    (1360, 470, 320, 190, '库存', ['库存ID', '批号', '数量', '有效期']),
    (40, 790, 300, 190, '会员', ['会员ID', '会员卡号', '积分']),
    (500, 790, 300, 190, '销售单', ['销售单ID', '单号', '金额']),
    (960, 790, 300, 190, '销售明细', ['明细ID', '数量', '金额']),
    (1360, 790, 320, 190, '采购单/明细', ['采购单ID', '采购明细ID']),
]

for (x, y, w, h, title, attrs) in entities:
    d.rounded_rectangle([x, y, x + w, y + h], radius=12, fill='#FFF9E6', outline='#D4AC0D', width=3)
    center_text(d, x + w / 2, y + 40, title, name_f, '#7D6608')
    for i, a in enumerate(attrs):
        center_text(d, x + w / 2, y + 90 + i * 30, a, attr_f, '#555555')


def relation(x1, y1, x2, y2, c1, c2):
    d.line([(x1, y1), (x2, y2)], fill='#666666', width=2)
    center_text(d, x1, y1 - 16, c1, card_f, '#c0392b')
    center_text(d, x2, y2 - 16, c2, card_f, '#c0392b')


# 关系连线（端点取实体边框中点）
# 角色(190,340) - 用户(190,470)
relation(190, 340, 190, 470, '1', 'N')
# 角色(340,245) - 菜单(500,245)
relation(340, 245, 500, 245, 'N', 'M')
# 用户(340,565) - 门店(500,565)
relation(340, 565, 500, 565, 'N', '1')
# 药品分类(1260,245) - 药品(1360,245)
relation(1260, 245, 1360, 245, '1', 'N')
# 供应商(1260,565) - 药品(1400,340)
relation(1260, 565, 1400, 340, '1', 'N')
# 药品(1520,340) - 库存(1520,470)
relation(1520, 340, 1520, 470, '1', 'N')
# 门店(800,565) - 库存(960,565)
relation(800, 565, 960, 565, '1', 'N')
# 用户(190,660) - 销售单(500,790)
relation(190, 660, 500, 790, '1', 'N')
# 会员(340,885) - 销售单(500,885)
relation(340, 885, 500, 885, '1', 'N')
# 销售单(800,885) - 销售明细(960,885)
relation(800, 885, 960, 885, '1', 'N')
# 采购单/明细(1360,885) - 销售明细? 改为 药品-采购明细
relation(1520, 660, 1520, 790, '1', 'N')

img.save(os.path.join(BASE, 'er.png'), dpi=(150, 150))
print('er.png saved')
