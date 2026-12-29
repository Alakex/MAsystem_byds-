# -*- coding: utf-8 -*-
"""生成《基于SpringBoot的连锁药店运营管理系统的设计与实现》论文文档"""
from docx import Document
from docx.shared import Pt, RGBColor
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.enum.table import WD_TABLE_ALIGNMENT
from docx.oxml.ns import qn

doc = Document()

# 设置 Normal 样式默认字体
normal = doc.styles['Normal']
normal.font.name = 'Times New Roman'
normal.font.size = Pt(12)
normal.element.get_or_add_rPr().get_or_add_rFonts().set(qn('w:eastAsia'), '宋体')


def set_run(run, east='宋体', size=12, bold=False, color=None):
    run.font.name = 'Times New Roman'
    run.font.size = Pt(size)
    run.font.bold = bold
    if color is not None:
        run.font.color.rgb = color
    rpr = run._element.get_or_add_rPr()
    rpr.get_or_add_rFonts().set(qn('w:eastAsia'), east)


def title(text):
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    run = p.add_run(text)
    set_run(run, '黑体', 22, True, RGBColor(0, 0, 0))
    return p


def subtitle(text):
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    run = p.add_run(text)
    set_run(run, '黑体', 14, False, RGBColor(0, 0, 0))
    return p


def heading(text, level=1):
    h = doc.add_heading(text, level=level)
    for run in h.runs:
        run.font.name = 'Times New Roman'
        run.font.bold = True
        run.font.color.rgb = RGBColor(0, 0, 0)
        rpr = run._element.get_or_add_rPr()
        rpr.get_or_add_rFonts().set(qn('w:eastAsia'), '黑体')
        if level == 1:
            run.font.size = Pt(16)
        elif level == 2:
            run.font.size = Pt(14)
        else:
            run.font.size = Pt(12)
    return h


def body(text, indent=True):
    p = doc.add_paragraph()
    p.paragraph_format.first_line_indent = Pt(24) if indent else Pt(0)
    p.paragraph_format.line_spacing = 1.5
    p.paragraph_format.space_after = Pt(6)
    run = p.add_run(text)
    set_run(run, '宋体', 12, False)
    return p


def bullet(text):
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


def add_table(headers, rows, widths=None):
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


def add_image(path, width_inches=6.0):
    from docx.shared import Inches
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    run = p.add_run()
    run.add_picture(path, width=Inches(width_inches))


# ==================== 封面区 ====================
title('基于SpringBoot的连锁药店运营管理系统的设计与实现')
subtitle('Design and Implementation of Chain Pharmacy Operation Management System Based on SpringBoot')
doc.add_paragraph()

# ==================== 摘要 ====================
heading('摘  要', 1)
body('随着我国医药零售行业连锁化、规模化程度不断提高，连锁药店普遍面临门店分布分散、'
     '商品与库存难以统一管控、药品效期管理压力大、会员营销数据割裂等管理难题。传统的人工'
     '记账或单店版管理软件已难以满足连锁企业多门店、跨区域的统一运营需求。为此，本文设计并'
     '实现了一套基于SpringBoot的连锁药店运营管理系统。')
body('系统采用前后端分离架构，后端基于Spring Boot 3.5与MyBatis-Plus框架，使用MySQL数据库进行'
     '数据持久化，采用JWT（JSON Web Token）实现无状态的身份认证，并结合基于角色的访问控制'
     '（RBAC）模型完成权限管理；前端基于Vue 3与Element Plus组件库构建，使用ECharts实现数据可视化。'
     '系统涵盖系统管理、药品管理、库存管理、采购管理、配送管理、财务管理、销售管理、会员管理以及数据看板等功能模块，'
     '实现了从药品档案建立、采购计划与入库、库存调拨与出库、财务对账到门店销售与会员积分的全流程信息化管理。')
body('系统设计遵循“高内聚、低耦合”的原则，将表现层、接口层、业务逻辑层与数据访问层进行分层，'
     '并对库存扣减、采购入库等关键业务采用事务控制以保证数据一致性。经功能测试验证，系统各项'
     '功能运行正常，界面友好、操作便捷，能够有效满足中小型连锁药店的日常运营管理需求，具有一定的'
     '实用价值与推广意义。')
body('关键词：Spring Boot；连锁药店；运营管理；MyBatis-Plus；Vue；前后端分离')

heading('Abstract', 1)
body('With the continuous improvement of chain and scale in China\'s pharmaceutical retail industry, '
     'chain pharmacies generally face management difficulties such as scattered store distribution, '
     'difficulty in unified control of commodities and inventory, high pressure of drug validity management, '
     'and fragmented member marketing data. In this paper, a chain pharmacy operation management system '
     'based on SpringBoot is designed and implemented.')
body('The system adopts a front-end and back-end separation architecture. The back-end is built on '
     'Spring Boot 3.5 and MyBatis-Plus, using MySQL for data persistence and JWT for stateless identity '
     'authentication, combined with the Role-Based Access Control (RBAC) model for permission management. '
     'The front-end is built with Vue 3 and Element Plus, and uses ECharts for data visualization. The '
     'system covers seven modules including system management, drug management, inventory management, '
     'purchase and warehousing, sales checkout, member management and data dashboard, realizing the whole '
     'process of informatization from drug file establishment, purchase warehousing, inventory warning, '
     'store sales to member points and business statistics.')
body('The system is designed following the principle of "high cohesion and low coupling", and adopts '
     'transaction control for key businesses such as inventory deduction and purchase warehousing to ensure '
     'data consistency. Functional tests show that the system runs normally with a friendly interface and '
     'convenient operation, which can effectively meet the daily operation and management needs of small and '
     'medium-sized chain pharmacies.')
body('Key words: Spring Boot; Chain Pharmacy; Operation Management; MyBatis-Plus; Vue; Front-end and Back-end Separation')

# ==================== 第1章 ====================
heading('第1章 绪论', 1)

heading('1.1 研究背景与意义', 2)
body('近年来，随着“健康中国”战略的深入实施和居民健康意识的不断增强，我国医药零售市场规模持续增长，'
     '连锁化、品牌化、专业化成为行业发展的主旋律。据行业统计，全国药店数量已突破60万家，连锁药店的门店'
     '数量与市场份额均呈逐年上升趋势。连锁药店通过统一的品牌形象和规模化采购降低了成本，但与此同时，'
     '多门店经营也带来了更为复杂的管理挑战：各门店的药品库存需要集中调配、药品的批号和效期需要严格'
     '追踪、会员数据需要跨门店共享、经营数据需要及时汇总分析。')
body('传统的人工盘点与记账方式效率低下、容易出错，而单机版或单店版管理软件又无法满足连锁企业“总部-门店”'
     '一体化管理的需要。因此，开发一套面向连锁药店的运营管理系统，利用信息化手段实现商品、库存、采购、'
     '销售、会员和经营数据的统一管理，对于提升药店运营效率、降低管理成本、保障用药安全、辅助经营决策'
     '具有重要的现实意义。')
body('从技术角度而言，Spring Boot框架凭借其“约定优于配置”的理念和丰富的生态，成为Java企业级应用开发的'
     '主流选择；Vue前端框架以其渐进式、组件化的特点，能够高效地构建交互友好的单页应用。将二者结合并应用'
     '于连锁药店管理领域，既是对主流开发技术的一次综合实践，也具有良好的工程应用价值。')

heading('1.2 国内外研究现状', 2)
body('在国外，医药零售行业信息化起步较早，以Walgreens、CVS等为代表的连锁药店巨头普遍采用成熟的ERP系统'
     '和供应链管理系统，实现了商品、库存、采购、销售、会员的全流程数字化管理，并将药品销售与电子健康记录、'
     '电子处方系统深度集成，形成了较为完善的信息化体系。')
body('在国内，随着“互联网+医疗健康”政策的推进，医药零售信息化建设发展迅速。各大连锁药店纷纷引入ERP、'
     'WMS（仓储管理）等系统，部分企业还构建了线上线下一体化（O2O）平台。然而，通用型ERP系统功能庞杂、'
     '实施成本高、定制周期长，对于广大中小型连锁药店而言负担较重；而市面上一些面向单体药店的轻量级软件'
     '又缺乏多门店统一管理和数据统计分析能力。因此，开发一套功能聚焦、成本可控、易于部署和维护的连锁药店'
     '运营管理系统，具有明确的市场需求和研究空间。')

heading('1.3 主要研究内容', 2)
body('本文围绕连锁药店运营管理系统的设计与实现，主要开展以下工作：')
bullet('对连锁药店运营管理的业务流程进行调研与分析，明确系统的功能需求与非功能需求，划分用户角色与权限；')
bullet('完成系统的总体架构设计、功能模块划分与数据库设计，建立规范的表结构与接口规范；')
bullet('基于Spring Boot、MyBatis-Plus、MySQL、Vue等主流技术完成系统前后端的编码实现；')
bullet('设计测试用例对系统进行功能测试，验证系统的正确性与可用性。')

heading('1.4 论文组织结构', 2)
body('本文共分为七章。第1章为绪论，介绍研究背景、现状与主要工作；第2章介绍系统开发所采用的关键技术；'
     '第3章进行系统需求分析；第4章阐述系统的总体设计，包括架构设计、功能模块设计与数据库设计；'
     '第5章详细介绍系统各功能模块的实现过程；第6章进行系统测试；第7章对全文进行总结并提出展望。')

# ==================== 第2章 ====================
heading('第2章 相关技术介绍', 1)

heading('2.1 Spring Boot框架', 2)
body('Spring Boot是基于Spring框架的快速开发脚手架，它通过自动配置、起步依赖和嵌入式Web服务器等机制，'
     '极大地简化了Spring应用的搭建与配置过程。开发者只需引入相应的起步依赖即可快速构建可独立运行的'
     'Web应用，无需编写繁琐的XML配置文件。本系统采用Spring Boot 3.5作为后端基础框架，负责RESTful接口'
     '的提供、依赖注入、事务管理与全局异常处理，有效提升了开发效率与系统可维护性。')

heading('2.2 MyBatis-Plus框架', 2)
body('MyBatis-Plus是MyBatis的增强工具，在保留MyBatis原生灵活性的基础上，提供了通用Mapper、条件构造器、'
     '分页插件、自动填充、逻辑删除等大量便捷功能，能够显著减少数据访问层的样板代码。本系统使用MyBatis-Plus'
     '的BaseMapper与IService实现基础增删改查，并通过自定义SQL完成多表关联分页查询与报表统计，兼顾了开发'
     '效率与复杂查询的可控性。')

heading('2.3 MySQL数据库', 2)
body('MySQL是一款开源的关系型数据库管理系统，具有体积小、速度快、成本低、生态完善等优点，被广泛应用于'
     '各类中小型Web应用。本系统选用MySQL作为数据存储方案，采用utf8mb4字符集以完整支持中文与特殊字符，'
     '通过主外键关系与索引设计保证数据的一致性与查询性能。')

heading('2.4 Vue与Element Plus', 2)
body('Vue是一套用于构建用户界面的渐进式JavaScript框架，其组件化开发模式和响应式数据绑定机制能够显著'
     '提升前端开发效率。Element Plus是面向Vue 3的桌面端组件库，提供了表格、表单、弹窗、菜单等丰富的'
     '界面组件。本系统前端基于Vue 3与Vite构建，采用Element Plus实现统一的界面风格，并结合Pinia进行'
     '状态管理、Vue Router进行路由管理、Axios进行网络请求封装。')

heading('2.5 JWT认证技术', 2)
body('JWT（JSON Web Token）是一种基于JSON的开放标准（RFC 7519），用于在各方之间安全地传递声明信息。'
     'JWT由头部、载荷和签名三部分组成，具有无状态、可扩展、跨域友好等特点。本系统在用户登录成功后由服务端'
     '签发JWT令牌，前端将令牌保存于本地并在每次请求时通过请求头携带，后端通过拦截器对令牌进行校验，'
     '从而实现了前后端分离架构下的身份认证与授权。')

# ==================== 第3章 ====================
heading('第3章 系统需求分析', 1)

heading('3.1 可行性分析', 2)
body('（1）技术可行性：系统所采用的Spring Boot、MyBatis-Plus、MySQL、Vue等均为成熟、开源、社区活跃的技术，'
     '相关文档与学习资源丰富，技术风险较低，能够满足系统开发需求。')
body('（2）经济可行性：系统全部基于开源软件构建，无需支付商业授权费用，硬件要求低，部署简单，总体开发'
     '与运维成本可控，具备良好的经济可行性。')
body('（3）操作可行性：系统采用B/S架构与图形化Web界面，操作人员通过浏览器即可使用，界面直观、交互友好，'
     '对操作人员的计算机水平要求不高，具备良好的操作可行性。')

heading('3.2 功能需求分析', 2)
body('通过对连锁药店运营业务流程的分析，系统需要实现以下功能：')
body('（1）系统管理模块：实现用户管理、角色管理、门店管理、菜单管理，支持基于角色的权限分配。')
body('（2）药品管理模块：实现药品分类管理、药品档案管理、供应商管理，支持药品信息的增删改查与分类维护。')
body('（3）库存管理模块：实现按门店、批号的多维度库存查询，提供库存预警与效期预警，便于及时补货与临期处理。')
body('（4）采购入库模块：实现采购单的新建、审核、入库与取消，入库后自动生成库存与入库记录。')
body('（5）销售管理模块：实现门店销售收银、销售记录查询，支持会员消费与积分累计。')
body('（6）会员管理模块：实现会员档案管理、积分明细查询，会员消费自动累计积分与消费额。')
body('（7）数据看板模块：实现今日/本月销售额、销售趋势、分类销售占比、门店销售对比、热销排行等经营数据的'
     '统计与可视化展示。')

heading('3.3 非功能需求分析', 2)
body('（1）性能需求：常规查询接口响应时间应在2秒以内，系统应能支持中小规模连锁药店（数十家门店、数万条'
     '商品与销售记录）的并发访问。')
body('（2）安全需求：采用JWT进行身份认证，密码以MD5加密存储，敏感接口通过角色注解进行权限校验，防止越权访问。')
body('（3）易用性需求：界面风格统一、操作流程简洁，提供必要的提示与校验，降低用户学习成本。')
body('（4）可维护性需求：采用分层架构与模块化设计，代码结构清晰、命名规范，便于后续扩展与维护。')

heading('3.4 系统角色分析', 2)
body('系统设置三类角色：超级管理员（admin）、店长（manager）与店员（staff）。超级管理员拥有系统全部权限，'
     '可进行用户、角色、门店、菜单等系统级管理；店长负责药品、分类、供应商、采购等业务管理；店员主要负责'
     '门店销售收银、销售记录与库存查询等日常操作。系统通过“角色-菜单”关联实现权限的动态分配。')

# ==================== 第4章 ====================
heading('第4章 系统总体设计', 1)

heading('4.1 系统架构设计', 2)
body('系统采用前后端分离的B/S架构。前端为基于Vue 3的单页应用，通过HTTP请求调用后端RESTful接口，'
     '后端采用Spring Boot分层架构。整体自上而下分为四层：')
bullet('表现层（View）：由Vue 3、Element Plus构成，负责页面展示与用户交互；')
bullet('接口层（Controller）：接收前端请求，进行参数校验，调用业务逻辑并返回统一格式的结果；')
bullet('业务逻辑层（Service）：实现具体业务规则，如登录认证、采购入库、库存扣减、积分累计等；')
bullet('数据访问层（Mapper）：基于MyBatis-Plus完成数据持久化操作。')
body('前后端之间通过JSON格式交互，跨域问题由后端统一配置CORS解决，开发阶段前端通过Vite代理转发请求，'
     '实现了前后端在开发与部署上的解耦。')
add_image(r'D:\毕业设计\chain-pharmacy\docs\architecture.png', 6.0)

heading('4.2 功能模块设计', 2)
body('系统功能模块划分为系统管理、药品管理、库存管理、采购管理、配送管理、财务管理、销售管理、会员管理、'
     '数据看板九大模块，各模块及其子功能如表4-1所示。')
add_table(
    ['模块', '子功能', '说明'],
    [
        ['系统管理', '用户/角色/门店/菜单/参数/日志/备份', '用户维护、RBAC权限、参数配置、操作日志、数据备份'],
        ['药品管理', '药品分类/药品档案/供应商', '药品基础资料维护'],
        ['库存管理', '库存查询/药品出库/入库记录', '按门店批号查询、库存预警、效期预警、出库管理'],
        ['采购管理', '采购计划/采购单/入库', '采购计划制定与转单、采购审核与入库'],
        ['配送管理', '库存调拨/配送管理', '门店间调拨、配送计划、出库与收货确认'],
        ['财务管理', '收付款管理/财务报表', '采购付款、销售收款、销售对账、收支报表'],
        ['销售管理', '销售收银/销售记录', '门店POS收银与销售查询'],
        ['会员管理', '会员档案/积分明细/优惠活动', '会员维护、消费积分、活动管理'],
        ['数据看板', '经营统计与图表', '销售趋势、占比、排行可视化'],
    ],
)
doc.add_paragraph()

heading('4.3 数据库设计', 2)
body('4.3.1 概念结构设计', 3)
body('根据业务需求，系统主要实体包括：用户、角色、菜单、门店、药品分类、供应商、药品、库存、入库记录、'
     '采购单/明细、销售单/明细、会员、积分流水、采购计划/明细、药品出库、配送调拨单、收付款记录、会员活动、'
     '系统参数、操作日志等。核心业务关系为：一个门店拥有多条库存记录；一种药品可对应多条不同批号的库存；'
     '一张采购单包含多条采购明细，审核入库后生成库存与入库记录；一张销售单包含多条销售明细，销售完成后扣减库存'
     '并可能为会员累计积分；门店间通过配送调拨单实现库存转移（出库扣减来源、收货增加目标）。')
add_image(r'D:\毕业设计\chain-pharmacy\docs\er.png', 6.5)
body('4.3.2 逻辑结构设计', 3)
body('系统共设计24张数据表，各表名称及用途如表4-2所示。')
add_table(
    ['序号', '表名', '说明'],
    [
        ['1', 'sys_user', '系统用户表'],
        ['2', 'sys_role', '角色表'],
        ['3', 'sys_menu', '菜单表'],
        ['4', 'sys_role_menu', '角色-菜单关联表'],
        ['5', 'sys_store', '门店表'],
        ['6', 'drug_category', '药品分类表'],
        ['7', 'supplier', '供应商表'],
        ['8', 'drug', '药品档案表'],
        ['9', 'stock', '库存表（按门店+批号）'],
        ['10', 'stock_in', '入库记录表'],
        ['11', 'purchase_order', '采购单表'],
        ['12', 'purchase_order_item', '采购明细表'],
        ['13', 'sale_order', '销售单表'],
        ['14', 'sale_order_item', '销售明细表'],
        ['15', 'member', '会员表'],
        ['16', 'member_points_log', '会员积分流水表'],
        ['17', 'sys_config', '系统参数表'],
        ['18', 'sys_oper_log', '操作日志表'],
        ['19', 'purchase_plan', '采购计划表'],
        ['20', 'purchase_plan_item', '采购计划明细表'],
        ['21', 'stock_out', '药品出库记录表'],
        ['22', 'delivery_order', '配送调拨单表'],
        ['23', 'payment_record', '收付款记录表'],
        ['24', 'member_activity', '会员优惠活动表'],
    ],
)
doc.add_paragraph()
body('4.3.3 关键表结构设计', 3)
body('系统核心表（用户表、药品表、销售单表）的字段设计如下：')
body('（1）用户表（sys_user）', indent=False)
add_table(
    ['字段名', '类型', '说明'],
    [
        ['id', 'BIGINT', '主键，自增'],
        ['username', 'VARCHAR(50)', '登录账号，唯一'],
        ['password', 'VARCHAR(100)', '密码（MD5加密）'],
        ['real_name', 'VARCHAR(50)', '姓名'],
        ['role_id', 'BIGINT', '角色ID'],
        ['store_id', 'BIGINT', '所属门店ID'],
        ['status', 'TINYINT', '状态 1启用 0禁用'],
        ['deleted', 'TINYINT', '逻辑删除标记'],
    ],
)
doc.add_paragraph()
body('（2）药品表（drug）', indent=False)
add_table(
    ['字段名', '类型', '说明'],
    [
        ['id', 'BIGINT', '主键，自增'],
        ['drug_code', 'VARCHAR(50)', '药品编码，唯一'],
        ['drug_name', 'VARCHAR(100)', '药品名称'],
        ['category_id', 'BIGINT', '分类ID'],
        ['supplier_id', 'BIGINT', '供应商ID'],
        ['spec', 'VARCHAR(50)', '规格'],
        ['unit', 'VARCHAR(20)', '单位'],
        ['purchase_price', 'DECIMAL(10,2)', '进货价'],
        ['sale_price', 'DECIMAL(10,2)', '零售价'],
        ['shelf_life', 'INT', '有效期（月）'],
    ],
)
doc.add_paragraph()
body('（3）销售单表（sale_order）', indent=False)
add_table(
    ['字段名', '类型', '说明'],
    [
        ['id', 'BIGINT', '主键，自增'],
        ['order_no', 'VARCHAR(50)', '销售单号，唯一'],
        ['store_id', 'BIGINT', '门店ID'],
        ['member_id', 'BIGINT', '会员ID'],
        ['total_amount', 'DECIMAL(12,2)', '应收金额'],
        ['discount_amount', 'DECIMAL(12,2)', '折扣金额'],
        ['pay_amount', 'DECIMAL(12,2)', '实收金额'],
        ['payment_method', 'VARCHAR(20)', '支付方式'],
        ['operator_id', 'BIGINT', '收银员ID'],
    ],
)
doc.add_paragraph()

heading('4.4 接口设计规范', 2)
body('系统接口遵循RESTful风格设计，统一以JSON格式传输数据，返回结果统一封装为{code, message, data}'
     '结构，其中code为200表示成功、401表示未登录、403表示无权限、500表示服务器错误。除登录接口外，'
     '所有接口均需在请求头中携带“Authorization”令牌。分页接口统一返回{total, records}结构。')

# ==================== 第5章 ====================
heading('第5章 系统详细设计与实现', 1)

heading('5.1 登录认证与权限模块', 2)
body('登录认证模块基于JWT实现。用户在登录页面输入账号密码后，前端调用登录接口，后端通过用户名查询用户'
     '信息，将输入密码的MD5值与数据库密文比对，校验通过后查询用户所属角色，根据角色加载其可访问的菜单树'
     '与权限标识，生成包含用户基本信息的JWT令牌一并返回前端。前端将令牌与菜单信息保存至本地，用于后续'
     '请求鉴权与侧边栏动态渲染。')
body('后端通过自定义拦截器对请求进行统一鉴权：拦截器解析请求头中的令牌并校验其有效性，将解析出的用户信息'
     '存入线程上下文；对于标注了@RequireRole注解的接口，进一步校验当前用户角色是否在允许访问的角色列表内，'
     '从而实现接口级的权限控制。密码修改、用户重置密码等功能同样通过该模块完成。')

heading('5.2 系统管理模块', 2)
body('系统管理模块实现用户、角色、门店、菜单的维护。用户管理支持按关键字、角色、门店多条件分页查询，'
     '新增用户时默认密码为123456并进行MD5加密；角色管理支持为角色分配菜单权限，采用“角色-菜单”关联表存储，'
     '分配时先删除旧关联再批量插入新关联；菜单管理以树形结构展示，支持目录、菜单、按钮三种类型；门店管理'
     '维护连锁企业的门店档案，为库存、采购、销售等业务提供门店维度支撑。')

heading('5.3 药品管理模块', 2)
body('药品管理模块维护药品分类、药品档案与供应商信息。药品分类采用父子结构，以树形表格展示；药品档案记录'
     '药品编码、名称、分类、供应商、规格、单位、厂家、批准文号、条形码、进价、售价、有效期等完整信息，'
     '列表页通过左连接关联分类与供应商名称并统计各药品的总库存量；供应商管理维护供应商的联系人、电话、'
     '地址等基础信息。')

heading('5.4 库存与采购入库模块', 2)
body('库存管理按“门店+药品+批号”维度记录库存，列表页关联展示药品名称、规格与门店名称，并根据有效期'
     '自动计算效期状态（正常/近效期/已过期），同时支持按库存预警值筛选低库存记录。')
body('采购入库模块实现采购单的完整生命周期管理：新建采购单时录入供应商、收货门店及多条采购明细，系统自动'
     '计算总金额并生成采购单号；采购单需经审核后方可入库；执行入库操作时，系统在事务控制下遍历采购明细，'
     '为每项药品生成批号与生产/有效期（依据药品有效期自动推算），写入库存表与入库记录表，并将采购单状态'
     '更新为已入库，保证了入库过程的数据一致性。')

heading('5.5 销售收银与会员模块', 2)
body('销售收银模块模拟门店POS收银流程：收银员在左侧药品区搜索并添加药品至购物车，选择门店、会员与支付'
     '方式后结算。后端创建销售单时先校验各药品的可用库存是否充足，然后保存销售单与销售明细，按“先到期'
     '先出”的原则逐批扣减库存；若关联会员，则按消费金额累计会员积分与累计消费额，并写入积分流水。销售记录'
     '模块支持按单号、会员、门店、日期范围查询销售单及其明细。')
body('会员管理模块维护会员档案，会员卡号由系统自动生成，支持会员积分明细的查询，会员消费积分与累计消费'
     '均由销售流程自动完成，实现了销售与会员营销的数据联动。')

heading('5.6 数据看板模块', 2)
body('数据看板模块通过聚合SQL对销售单、销售明细、库存、药品等数据进行统计，向前端提供今日销售额、本月'
     '销售额、今日订单数、药品总数、会员总数、门店总数、库存预警数、近效期批次数等关键指标，以及近14天'
     '销售趋势、分类销售占比、各门店销售对比、热销药品排行等图表数据。前端使用ECharts以折线图、饼图、'
     '柱状图等形式进行可视化展示，帮助管理者直观掌握经营状况。')

heading('5.7 配送管理模块', 2)
body('配送管理模块实现门店间的库存调拨与配送。用户创建调拨/配送单时选择来源门店、目标门店、药品与数量，'
     '单据初始为“计划中”状态；执行出库时，系统在事务控制下扣减来源门店库存并写入出库流水，状态变为“已出库”；'
     '收货确认时，系统按批号向目标门店新增库存（沿用来源批次效期或按药品有效期推算），状态变为“已收货”。'
     '该模块通过单据类型区分库存调拨与配送两种业务场景。')

heading('5.8 财务管理模块', 2)
body('财务管理模块提供收付款登记、销售对账与财务报表功能。收付款管理支持登记采购付款与销售收款，记录金额、'
     '支付方式与关联业务单号；销售对账按销售单汇总应收、实收与已收款并计算差额，便于核对资金到账情况；'
     '财务报表按月汇总收入与支出并计算净额，配合前端图表直观展示经营收支情况。')

heading('5.9 系统参数、操作日志与数据备份', 2)
body('系统参数模块以键值对形式维护系统名称、库存预警默认值、积分比例等配置；操作日志通过拦截器自动记录'
     'POST/PUT/DELETE 写操作的操作人、操作内容、IP、耗时与结果，便于审计追踪；数据备份模块支持将全部业务表'
     '导出为 JSON 文件、并从备份文件恢复数据，为系统数据安全提供保障。')

# ==================== 第6章 ====================
heading('第6章 系统测试', 1)

heading('6.1 测试环境', 2)
add_table(
    ['项目', '配置'],
    [
        ['操作系统', 'Windows 10/11'],
        ['数据库', 'MySQL 8.0'],
        ['后端', 'JDK 25 + Spring Boot 3.5.16 + MyBatis-Plus 3.5.9'],
        ['前端', 'Node.js 18 + Vue 3 + Vite 5'],
        ['浏览器', 'Chrome / Edge'],
    ],
)
doc.add_paragraph()

heading('6.2 功能测试用例', 2)
body('系统采用黑盒测试方法，对主要功能模块设计了测试用例，部分代表性测试用例如表6-2所示。')
add_table(
    ['编号', '模块', '测试内容', '预期结果', '实际结果'],
    [
        ['T01', '登录', '输入正确的admin账号与密码', '登录成功并跳转首页', '通过'],
        ['T02', '登录', '输入错误密码', '提示用户名或密码错误', '通过'],
        ['T03', '用户', '新增用户并分配角色', '用户创建成功，可正常登录', '通过'],
        ['T04', '角色', '为角色分配菜单权限', '该角色登录后仅显示已授权菜单', '通过'],
        ['T05', '药品', '新增药品档案', '药品信息保存成功', '通过'],
        ['T06', '采购', '新建采购单并审核、入库', '入库后库存与入库记录正确增加', '通过'],
        ['T07', '库存', '查询低库存/近效期药品', '正确筛选并标识预警信息', '通过'],
        ['T08', '销售', '收银结算并扣减库存', '生成销售单，库存正确扣减', '通过'],
        ['T09', '会员', '会员消费后查看积分', '积分与累计消费正确增加', '通过'],
        ['T10', '看板', '查看经营统计图表', '图表数据与销售记录一致', '通过'],
        ['T11', '配送', '创建调拨单并出库、收货', '来源门店扣减、目标门店增加库存', '通过'],
        ['T12', '财务', '登记收款并查看对账报表', '报表收入与对账差额正确', '通过'],
    ],
)
doc.add_paragraph()

heading('6.3 测试结果分析', 2)
body('经测试，系统各项功能均能按照需求正常实现，界面操作流畅，异常输入能够给出合理提示，关键业务（采购'
     '入库、销售扣减库存）在并发与异常情况下能够通过事务回滚保证数据一致性。测试结果表明，系统达到了预期'
     '的设计目标，能够满足连锁药店日常运营管理的基本需求。')

# ==================== 第7章 ====================
heading('第7章 总结与展望', 1)
heading('7.1 工作总结', 2)
body('本文针对连锁药店运营管理的实际需求，设计并实现了一套基于SpringBoot的连锁药店运营管理系统。系统采用'
     '前后端分离架构，后端基于Spring Boot、MyBatis-Plus与MySQL，前端基于Vue 3、Element Plus与ECharts，'
     '实现了系统管理、药品管理、库存管理、采购管理、配送管理、财务管理、销售管理、会员管理与数据看板等功能模块。系统通过JWT'
     '实现身份认证，通过RBAC模型实现权限控制，通过事务机制保障了采购入库、调拨出库与收货、销售扣减库存的数据一致性。'
     '测试结果表明系统运行稳定、功能完整，基本达到了设计目标。')
body('通过本课题的研究与实践，本人加深了对Spring Boot、MyBatis-Plus、Vue等主流开发技术的理解，熟悉了'
     '前后端分离项目的完整开发流程，掌握了数据库设计、接口设计、权限控制、事务管理等企业级开发的核心方法，'
     '综合实践能力得到了较大提升。')

heading('7.2 不足与展望', 2)
body('由于时间与能力所限，系统仍存在一些可以改进之处：一是当前密码采用MD5加密，后续可升级为BCrypt等更'
     '安全的加密算法；二是会员等级与折扣策略较为简单，可进一步引入更为灵活的营销规则；三是尚未集成药品'
     '电子监管码扫码、处方管理、医保结算等专业功能。未来可从以下方面进行完善：引入药品电子监管码与扫码枪'
     '支持、对接医保与线上商城、增加采购计划智能预测与库存智能调拨、完善操作日志与审计功能，并进一步优化'
     '系统性能与移动端适配，使系统更加完善和实用。')

# ==================== 参考文献 ====================
heading('参考文献', 1)
refs = [
    '[1] Craig Walls. Spring Boot in Action[M]. Manning Publications, 2016.',
    '[2] 翟永超. Spring Cloud微服务实战[M]. 北京: 电子工业出版社, 2017.',
    '[3] 杨开振. 深入浅出MyBatis技术原理与实战[M]. 北京: 电子工业出版社, 2016.',
    '[4] 尤雨溪. Vue.js设计与实现[M]. 北京: 人民邮电出版社, 2022.',
    '[5] 王珊, 萨师煊. 数据库系统概论(第5版)[M]. 北京: 高等教育出版社, 2014.',
    '[6] MyBatis-Plus官方文档[EB/OL]. https://baomidou.com/.',
    '[7] Spring Boot官方文档[EB/OL]. https://spring.io/projects/spring-boot.',
    '[8] Vue.js官方文档[EB/OL]. https://cn.vuejs.org/.',
    '[9] Element Plus官方文档[EB/OL]. https://element-plus.org/.',
    '[10] Jones M, Bradley J, Sakimura N. JSON Web Token (JWT): RFC 7519[S]. IETF, 2015.',
]
for r in refs:
    p = doc.add_paragraph()
    p.paragraph_format.line_spacing = 1.5
    run = p.add_run(r)
    set_run(run, '宋体', 12, False)

# ==================== 致谢 ====================
heading('致  谢', 1)
body('本论文的完成离不开老师的悉心指导和同学们的帮助。在此，谨向在毕业设计过程中给予我指导、关心和帮助的'
     '各位老师、同学表示衷心的感谢。同时，也感谢在系统开发过程中提供帮助的所有人。由于本人水平有限，'
     '文中难免存在不足之处，恳请各位老师批评指正。')

out = r'D:\毕业设计\chain-pharmacy\docs\连锁药店运营管理系统设计与实现.docx'
doc.save(out)
print('saved:', out)
