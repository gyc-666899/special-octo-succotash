from pathlib import Path
from datetime import date
from PIL import Image, ImageDraw, ImageFont
from docx import Document
from docx.enum.section import WD_SECTION
from docx.enum.table import WD_CELL_VERTICAL_ALIGNMENT, WD_TABLE_ALIGNMENT
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.oxml import OxmlElement
from docx.oxml.ns import qn
from docx.shared import Inches, Pt, RGBColor


ROOT = Path(__file__).resolve().parents[1]
OUT = ROOT / "docs" / "generated"
ASSETS = OUT / "assets"
OUT.mkdir(parents=True, exist_ok=True)
ASSETS.mkdir(parents=True, exist_ok=True)

BLUE = "2E74B5"
DARK = "1F4D78"
NAVY = "17365D"
GRAY = "666666"
LIGHT = "F2F4F7"
PALE = "E8EEF5"
WHITE = "FFFFFF"
BLACK = "111111"
FONT = "Microsoft YaHei"
TODAY = date.today().isoformat()


ROUTES = [
    ("/login", "登录/注册", "匿名用户", "账号登录、注册、身份进入"),
    ("/index", "工作台", "辅导员", "公告、批次、快捷入口、概览"),
    ("/announcements", "公告中心", "全体用户", "公告浏览与等级提示"),
    ("/form", "信息填报", "辅导员", "基础信息、经历、图片、批次提交"),
    ("/record", "审批记录", "辅导员", "批次状态、驳回原因、撤回"),
    ("/ai", "AI 助手", "辅导员", "画像报告、文本润色、问答"),
    ("/mail", "邮箱中心", "已登录用户", "连接测试、收件箱、发送邮件"),
    ("/map", "校园地图", "全体用户", "地点查询与校区信息"),
    ("/contact", "通讯录", "已登录用户", "辅导员检索和列表"),
    ("/contactDetail", "通讯录详情", "已登录用户", "个人资料与经历详情"),
    ("/mine", "个人中心", "辅导员", "个人资料维护与变更申请"),
    ("/more", "更多功能", "全体用户", "功能聚合入口"),
    ("/admin", "管理工作台", "管理员", "用户、批次、审核、公告、统计"),
]

MODULES = [
    ("认证与权限", "LoginController、AuthService、JwtInterceptor", "登录、注册、JWT 校验、角色控制"),
    ("用户档案", "UserInfoController、ExpController", "基础资料、工作经历、学习经历"),
    ("采集批次", "BatchController、RecordController", "批次查询、填报提交、撤回、状态跟踪"),
    ("审批管理", "AdminController、ChangeController", "记录审核、变更审核、用户与批次管理"),
    ("内容服务", "AnnouncementController、DictController", "公告与数据字典"),
    ("智能服务", "AiController、DeepSeekAiAssistantService", "画像、润色、问答和规则降级"),
    ("通信与文件", "MailController、UploadController", "QQ 邮箱、OSS/本地上传"),
    ("查询与监控", "DashboardController、ContactController、HealthController", "概览、通讯录、健康检查、客户端监控"),
]

APIS = [
    ("认证", "POST", "/api/login", "登录并返回 JWT"), ("认证", "POST", "/api/register", "注册辅导员"),
    ("用户", "GET", "/api/user/me", "查询本人资料"), ("用户", "PUT", "/api/user/me", "更新本人资料"),
    ("工作台", "GET", "/api/dashboard/overview", "首页聚合概览"),
    ("批次", "GET", "/api/batch/list", "查询采集批次"), ("批次", "GET", "/api/batch/{id}", "查询批次详情"),
    ("填报", "GET", "/api/record/batch", "查询本人批次记录"), ("填报", "GET", "/api/record/batch/{batchId}", "查询批次填报数据"),
    ("填报", "POST", "/api/record/submit/{batchId}", "提交审核"), ("填报", "POST", "/api/record/cancel/{batchId}", "撤回提交"),
    ("经历", "GET", "/api/exp/list", "查询工作/学习经历"), ("经历", "POST", "/api/exp/work", "新增工作经历"),
    ("经历", "PUT", "/api/exp/work/{id}", "更新工作经历"), ("经历", "DELETE", "/api/exp/work/{id}", "删除工作经历"),
    ("经历", "POST", "/api/exp/study", "新增学习经历"), ("经历", "PUT", "/api/exp/study/{id}", "更新学习经历"),
    ("经历", "DELETE", "/api/exp/study/{id}", "删除学习经历"),
    ("变更", "GET", "/api/change/list", "查询变更申请"), ("变更", "POST", "/api/change", "提交变更申请"),
    ("公告", "GET", "/api/announcement/latest", "查询最新公告"),
    ("通讯录", "GET", "/api/contact/list", "分页检索通讯录"), ("通讯录", "GET", "/api/contact/{id}", "查询联系人详情"),
    ("字典", "GET", "/api/dict/{type}", "按类型查询字典"), ("上传", "POST", "/api/upload", "上传图片文件"),
    ("AI", "GET", "/api/ai/profile-report", "生成个人画像报告"), ("AI", "POST", "/api/ai/polish", "润色文本"),
    ("AI", "POST", "/api/ai/assistant", "智能问答"),
    ("邮箱", "GET", "/api/mail/status", "查询邮箱配置状态"), ("邮箱", "GET", "/api/mail/test", "测试邮箱连接"),
    ("邮箱", "GET", "/api/mail/inbox", "读取收件箱"), ("邮箱", "POST", "/api/mail/send", "发送邮件"),
    ("管理", "GET", "/api/admin/stats", "管理统计"), ("管理", "GET", "/api/admin/analytics", "分析数据"),
    ("管理", "GET/POST", "/api/admin/users", "查询/保存用户"), ("管理", "DELETE", "/api/admin/users/{id}", "删除用户"),
    ("管理", "GET/POST", "/api/admin/batches", "查询/保存批次"), ("管理", "DELETE", "/api/admin/batches/{id}", "删除批次"),
    ("管理", "GET", "/api/admin/records", "查询待审记录"), ("管理", "POST", "/api/admin/records/{id}/approve", "通过填报"),
    ("管理", "POST", "/api/admin/records/{id}/reject", "驳回填报"), ("管理", "GET", "/api/admin/changes", "查询变更申请"),
    ("管理", "POST", "/api/admin/changes/{id}/approve", "通过变更"), ("管理", "POST", "/api/admin/changes/{id}/reject", "驳回变更"),
    ("管理", "GET/POST", "/api/admin/announcements", "查询/保存公告"), ("管理", "DELETE", "/api/admin/announcements/{id}", "删除公告"),
    ("监控", "POST", "/api/monitor/client", "接收前端监控事件"), ("健康", "GET", "/api/health", "服务与数据库健康状态"),
]

TABLES = {
    "user": [("id", "BIGINT", "PK, AI", "用户主键"), ("job_no", "VARCHAR(30)", "NN, UQ", "工号/登录账号"),
             ("password", "VARCHAR(100)", "NN", "密码摘要"), ("name", "VARCHAR(20)", "NN", "姓名"),
             ("college", "VARCHAR(50)", "NN", "学院"), ("gender", "VARCHAR(6)", "", "性别"),
             ("politics", "VARCHAR(30)", "", "政治面貌"), ("highest_edu", "VARCHAR(50)", "", "最高学历"),
             ("campus", "VARCHAR(30)", "", "校区"), ("office_addr", "VARCHAR(100)", "", "办公地点"),
             ("phone", "VARCHAR(30)", "", "联系电话"), ("email", "VARCHAR(100)", "", "邮箱"),
             ("age", "INT", "", "年龄"), ("cert_img", "VARCHAR(255)", "", "证件照地址"),
             ("life_imgs", "TEXT", "", "生活照地址集合"), ("role", "VARCHAR(20)", "DEF COUNSELOR", "角色"),
             ("create_time", "DATETIME", "DEF NOW", "创建时间"), ("update_time", "DATETIME", "AUTO", "更新时间")],
    "collection_batch": [("id", "BIGINT", "PK, AI", "批次主键"), ("batch_name", "VARCHAR(100)", "NN", "批次名称"),
                         ("start_time", "DATETIME", "NN", "开始时间"), ("end_time", "DATETIME", "NN", "结束时间"),
                         ("is_open", "TINYINT", "DEF 1", "是否开放"), ("create_time", "DATETIME", "DEF NOW", "创建时间")],
    "batch_record": [("id", "BIGINT", "PK, AI", "记录主键"), ("user_id", "BIGINT", "NN, FK", "辅导员"),
                     ("batch_id", "BIGINT", "NN, FK", "采集批次"), ("status", "TINYINT", "NN", "1未填/2审核中/3通过/4驳回"),
                     ("reject_reason", "TEXT", "", "驳回原因"), ("submit_time", "DATETIME", "", "提交时间")],
    "work_exp": [("id", "BIGINT", "PK, AI", "工作经历主键"), ("user_id", "BIGINT", "NN, FK", "所属用户"),
                 ("unit", "VARCHAR(100)", "", "任职单位"), ("start_date", "DATE", "", "开始日期"),
                 ("end_date", "DATE", "", "结束日期"), ("work_type", "VARCHAR(30)", "", "任职类别"),
                 ("student_type", "VARCHAR(30)", "", "学生类型"), ("student_count", "INT", "", "学生人数"),
                 ("grade", "VARCHAR(50)", "", "带教年级")],
    "study_exp": [("id", "BIGINT", "PK, AI", "学习经历主键"), ("user_id", "BIGINT", "FK", "所属用户"),
                  ("edu_type", "VARCHAR(50)", "", "学历类型"), ("school", "VARCHAR(100)", "", "院校"),
                  ("major", "VARCHAR(50)", "", "专业"), ("in_date", "DATE", "", "入学日期"), ("out_date", "DATE", "", "毕业日期")],
    "update_record": [("id", "BIGINT", "PK, AI", "变更主键"), ("user_id", "BIGINT", "", "申请用户"),
                      ("change_content", "TEXT", "", "变更 JSON"), ("status", "TINYINT", "", "1审核中/2通过/3驳回"),
                      ("reject_reason", "TEXT", "", "驳回原因"), ("create_time", "DATETIME", "DEF NOW", "申请时间")],
    "announcement": [("id", "BIGINT", "PK, AI", "公告主键"), ("title", "VARCHAR(120)", "NN", "标题"),
                     ("content", "TEXT", "", "内容"), ("level", "VARCHAR(20)", "DEF info", "info/warn/urgent"),
                     ("is_top", "TINYINT", "DEF 0", "是否置顶"), ("publish_time", "DATETIME", "DEF NOW", "发布时间")],
    "dict": [("id", "INT", "PK, AI", "字典主键"), ("type", "VARCHAR(20)", "", "edu/college/politic"),
             ("label", "VARCHAR(50)", "", "显示文本"), ("value", "VARCHAR(50)", "", "存储值")],
}

INDEXES = [
    ("idx_user_role", "user(role)", "角色筛选"), ("idx_user_college", "user(college)", "学院筛选"),
    ("idx_user_edu", "user(highest_edu)", "学历统计"), ("idx_user_politics", "user(politics)", "政治面貌统计"),
    ("idx_user_campus", "user(campus)", "校区筛选"), ("idx_batch_open_time", "collection_batch(is_open,start_time,end_time)", "有效批次查询"),
    ("idx_batch_record_user", "batch_record(user_id,batch_id)", "用户批次记录"), ("idx_batch_record_status", "batch_record(status,submit_time)", "审核队列"),
    ("idx_work_user_start", "work_exp(user_id,start_date)", "工作经历排序"), ("idx_study_user_in", "study_exp(user_id,in_date)", "学习经历排序"),
    ("idx_update_user_status", "update_record(user_id,status,create_time)", "个人变更记录"), ("idx_update_status_time", "update_record(status,create_time)", "变更审核队列"),
    ("idx_announcement_top_time", "announcement(is_top,publish_time)", "公告排序"), ("idx_dict_type", "dict(type)", "字典查询"),
]


def set_font(run, size=10.5, bold=False, color=BLACK, italic=False):
    run.font.name = FONT
    run._element.get_or_add_rPr().rFonts.set(qn("w:eastAsia"), FONT)
    run._element.get_or_add_rPr().rFonts.set(qn("w:ascii"), "Calibri")
    run.font.size = Pt(size)
    run.bold = bold
    run.italic = italic
    run.font.color.rgb = RGBColor.from_string(color)


def shade(cell, fill):
    tc_pr = cell._tc.get_or_add_tcPr()
    shd = tc_pr.find(qn("w:shd")) or OxmlElement("w:shd")
    shd.set(qn("w:fill"), fill)
    tc_pr.append(shd)


def set_cell_margins(cell, top=80, start=120, bottom=80, end=120):
    tc = cell._tc
    tc_pr = tc.get_or_add_tcPr()
    mar = tc_pr.first_child_found_in("w:tcMar")
    if mar is None:
        mar = OxmlElement("w:tcMar")
        tc_pr.append(mar)
    for tag, val in (("top", top), ("start", start), ("bottom", bottom), ("end", end)):
        node = mar.find(qn(f"w:{tag}")) or OxmlElement(f"w:{tag}")
        node.set(qn("w:w"), str(val)); node.set(qn("w:type"), "dxa"); mar.append(node)


def set_repeat_header(row):
    tr_pr = row._tr.get_or_add_trPr()
    tbl_header = OxmlElement("w:tblHeader"); tbl_header.set(qn("w:val"), "true"); tr_pr.append(tbl_header)


def set_table_widths(table, widths):
    table.autofit = False
    table.alignment = WD_TABLE_ALIGNMENT.LEFT
    total = sum(widths)
    tbl_pr = table._tbl.tblPr
    tbl_w = tbl_pr.first_child_found_in("w:tblW")
    tbl_w.set(qn("w:w"), str(total)); tbl_w.set(qn("w:type"), "dxa")
    tbl_ind = OxmlElement("w:tblInd"); tbl_ind.set(qn("w:w"), "120"); tbl_ind.set(qn("w:type"), "dxa"); tbl_pr.append(tbl_ind)
    grid = table._tbl.tblGrid
    for child in list(grid): grid.remove(child)
    for width in widths:
        col = OxmlElement("w:gridCol"); col.set(qn("w:w"), str(width)); grid.append(col)
    for row in table.rows:
        for idx, cell in enumerate(row.cells):
            cell.width = Inches(widths[idx] / 1440)
            tc_w = cell._tc.get_or_add_tcPr().first_child_found_in("w:tcW")
            tc_w.set(qn("w:w"), str(widths[idx])); tc_w.set(qn("w:type"), "dxa")
            set_cell_margins(cell)


def add_table(doc, headers, rows, widths=None, font_size=8.5):
    table = doc.add_table(rows=1, cols=len(headers))
    table.style = "Table Grid"
    if widths is None:
        widths = [9360 // len(headers)] * len(headers); widths[-1] += 9360 - sum(widths)
    for i, text in enumerate(headers):
        cell = table.rows[0].cells[i]; shade(cell, LIGHT); cell.vertical_alignment = WD_CELL_VERTICAL_ALIGNMENT.CENTER
        p = cell.paragraphs[0]; p.alignment = WD_ALIGN_PARAGRAPH.CENTER
        set_font(p.add_run(str(text)), font_size, True, NAVY)
    set_repeat_header(table.rows[0])
    for row_data in rows:
        cells = table.add_row().cells
        for i, value in enumerate(row_data):
            cells[i].vertical_alignment = WD_CELL_VERTICAL_ALIGNMENT.CENTER
            p = cells[i].paragraphs[0]; p.paragraph_format.space_after = Pt(0)
            p.alignment = WD_ALIGN_PARAGRAPH.CENTER if i < len(headers) - 1 and len(str(value)) < 18 else WD_ALIGN_PARAGRAPH.LEFT
            set_font(p.add_run(str(value)), font_size)
    set_table_widths(table, widths)
    doc.add_paragraph().paragraph_format.space_after = Pt(0)
    return table


def field(run, instruction):
    begin = OxmlElement("w:fldChar"); begin.set(qn("w:fldCharType"), "begin")
    instr = OxmlElement("w:instrText"); instr.set(qn("xml:space"), "preserve"); instr.text = instruction
    separate = OxmlElement("w:fldChar"); separate.set(qn("w:fldCharType"), "separate")
    text = OxmlElement("w:t"); text.text = "1"
    end = OxmlElement("w:fldChar"); end.set(qn("w:fldCharType"), "end")
    for node in (begin, instr, separate, text, end): run._r.append(node)


def setup_doc(title, subtitle):
    doc = Document()
    section = doc.sections[0]
    section.page_width = Inches(8.5); section.page_height = Inches(11)
    section.top_margin = Inches(1); section.bottom_margin = Inches(1); section.left_margin = Inches(1); section.right_margin = Inches(1)
    section.header_distance = Inches(0.492); section.footer_distance = Inches(0.492)
    styles = doc.styles
    normal = styles["Normal"]; normal.font.name = "Calibri"; normal.font.size = Pt(10.5)
    normal._element.rPr.rFonts.set(qn("w:eastAsia"), FONT)
    normal.paragraph_format.space_after = Pt(6); normal.paragraph_format.line_spacing = 1.1
    for name, size, color, before, after in (("Heading 1", 16, BLUE, 16, 8), ("Heading 2", 13, BLUE, 12, 6), ("Heading 3", 12, DARK, 8, 4)):
        s = styles[name]; s.font.name = "Calibri"; s.font.size = Pt(size); s.font.bold = True; s.font.color.rgb = RGBColor.from_string(color)
        s._element.rPr.rFonts.set(qn("w:eastAsia"), FONT); s.paragraph_format.space_before = Pt(before); s.paragraph_format.space_after = Pt(after); s.paragraph_format.keep_with_next = True
    header = section.header.paragraphs[0]; header.alignment = WD_ALIGN_PARAGRAPH.LEFT
    set_font(header.add_run("高校辅导员信息管理系统 | 设计文档"), 8.5, False, GRAY)
    footer = section.footer.paragraphs[0]; footer.alignment = WD_ALIGN_PARAGRAPH.RIGHT
    set_font(footer.add_run("第 "), 8.5, False, GRAY); field(footer.add_run(), "PAGE"); set_font(footer.add_run(" 页"), 8.5, False, GRAY)
    p = doc.add_paragraph(); p.paragraph_format.space_before = Pt(42); p.paragraph_format.space_after = Pt(8)
    set_font(p.add_run(title), 25, True, NAVY)
    p = doc.add_paragraph(); p.paragraph_format.space_after = Pt(22)
    set_font(p.add_run(subtitle), 13, False, GRAY)
    meta = [("项目", "高校辅导员信息管理系统"), ("文档版本", "V1.0"), ("基线", "Git 提交 8b30c82"), ("编制日期", TODAY), ("适用范围", "课程设计、开发实施与验收")]
    add_table(doc, ["属性", "内容"], meta, [1800, 7560], 9)
    p = doc.add_paragraph(); p.paragraph_format.space_before = Pt(12)
    set_font(p.add_run("编制说明"), 11, True, DARK)
    add_para(doc, "本文档完全依据当前仓库中的 Spring Boot、Vue、SQL、Docker 与配置代码编制。敏感密钥不进入文档，外部服务仅描述配置边界。")
    doc.add_page_break()
    add_heading(doc, "文档目录", 1)
    add_para(doc, "目录由 Word 标题样式自动生成。打开文档后可在“引用 > 目录”中插入或更新自动目录。")
    return doc


def add_heading(doc, text, level=1):
    return doc.add_heading(text, level=level)


def add_para(doc, text, bold_prefix=None):
    p = doc.add_paragraph(); p.paragraph_format.widow_control = True
    if bold_prefix and text.startswith(bold_prefix):
        set_font(p.add_run(bold_prefix), 10.5, True); set_font(p.add_run(text[len(bold_prefix):]), 10.5)
    else: set_font(p.add_run(text), 10.5)
    return p


def add_bullets(doc, items):
    for item in items:
        p = doc.add_paragraph(style="List Bullet"); p.paragraph_format.left_indent = Inches(.5); p.paragraph_format.first_line_indent = Inches(-.25); p.paragraph_format.space_after = Pt(4)
        set_font(p.add_run(item), 10.5)


def add_steps(doc, items):
    for item in items:
        p = doc.add_paragraph(style="List Number"); p.paragraph_format.left_indent = Inches(.5); p.paragraph_format.first_line_indent = Inches(-.25); p.paragraph_format.space_after = Pt(4)
        set_font(p.add_run(item), 10.5)


def font(size=24, bold=False):
    path = Path("C:/Windows/Fonts/msyhbd.ttc" if bold else "C:/Windows/Fonts/msyh.ttc")
    return ImageFont.truetype(str(path), size)


def box(draw, xy, title, lines=(), fill="#F2F4F7", outline="#2E74B5"):
    draw.rounded_rectangle(xy, radius=12, fill=fill, outline=outline, width=3)
    x1, y1, x2, y2 = xy
    draw.text((x1 + 16, y1 + 12), title, font=font(25, True), fill="#17365D")
    y = y1 + 52
    for line in lines:
        draw.text((x1 + 16, y), line, font=font(18), fill="#333333"); y += 30


def arrow(draw, start, end):
    draw.line((start, end), fill="#5B7083", width=4)
    x, y = end; draw.polygon([(x, y), (x - 14, y - 7), (x - 14, y + 7)], fill="#5B7083")


def make_architecture():
    img = Image.new("RGB", (1500, 920), "white"); d = ImageDraw.Draw(img)
    d.text((45, 22), "系统逻辑架构", font=font(36, True), fill="#17365D")
    box(d, (80, 100, 1420, 210), "访问层", ("PC 管理工作台  |  手机 H5  |  HTTPS/局域网",), "#E8EEF5")
    box(d, (80, 270, 1420, 400), "前端表现层（Vue 3 + Vant + Vue Router + Axios）", ("路由懒加载、国际化、网络进度、客户端监控、响应式布局",), "#F4F7FA")
    box(d, (80, 460, 1420, 610), "后端应用层（Spring Boot）", ("认证权限 | 档案经历 | 采集审批 | 公告字典 | AI | 邮箱 | 上传 | 监控",), "#E8EEF5")
    box(d, (80, 670, 440, 840), "数据层", ("MyBatis-Plus", "MySQL 8 / H2"), "#F4F7FA")
    box(d, (570, 670, 930, 840), "外部智能服务", ("DeepSeek API", "规则引擎降级"), "#F4F7FA")
    box(d, (1060, 670, 1420, 840), "外部基础服务", ("QQ SMTP/IMAP", "阿里云 OSS/本地文件"), "#F4F7FA")
    for y1, y2 in ((210,270),(400,460),(610,670)): arrow(d, (750,y1), (750,y2-5))
    path = ASSETS / "architecture.png"; img.save(path); return path


def make_flow():
    img = Image.new("RGB", (1500, 650), "white"); d = ImageDraw.Draw(img)
    d.text((45, 22), "信息采集与审核主流程", font=font(36, True), fill="#17365D")
    labels = [("登录", "JWT 身份"), ("选择批次", "检查开放期"), ("维护档案", "基础信息与经历"), ("提交", "状态=审核中"), ("管理员审核", "通过或驳回"), ("结果反馈", "记录/原因")]
    x = 55
    for i,(a,b) in enumerate(labels):
        box(d,(x,210,x+205,390),a,(b,),"#F2F4F7" if i%2 else "#E8EEF5")
        if i < len(labels)-1: arrow(d,(x+205,300),(x+245,300))
        x += 245
    path=ASSETS/"workflow.png"; img.save(path); return path


def make_er():
    img=Image.new("RGB",(1600,1000),"white"); d=ImageDraw.Draw(img)
    d.text((45,22),"核心数据实体关系图",font=font(36,True),fill="#17365D")
    coords={"user":(80,160,470,340),"batch_record":(610,160,1000,340),"collection_batch":(1130,160,1520,340),
            "work_exp":(80,470,470,650),"study_exp":(610,470,1000,650),"update_record":(1130,470,1520,650),
            "announcement":(340,770,730,930),"dict":(870,770,1260,930)}
    lines={"user":["PK id","UQ job_no","role, college"],"batch_record":["PK id","FK user_id","FK batch_id, status"],
           "collection_batch":["PK id","batch_name","start/end, is_open"],"work_exp":["PK id","FK user_id","unit, dates"],
           "study_exp":["PK id","FK user_id","school, major"],"update_record":["PK id","user_id","content, status"],
           "announcement":["PK id","title, level","is_top"],"dict":["PK id","type, label","value"]}
    for name,xy in coords.items(): box(d,xy,name,lines[name],"#F4F7FA")
    for a,b in [("user","batch_record"),("collection_batch","batch_record"),("user","work_exp"),("user","study_exp"),("user","update_record")]:
        ax=(coords[a][2],(coords[a][1]+coords[a][3])//2); bx=(coords[b][0],(coords[b][1]+coords[b][3])//2)
        d.line((ax,bx),fill="#5B7083",width=4)
    path=ASSETS/"er.png"; img.save(path); return path


def make_wireframes():
    img=Image.new("RGB",(1600,1120),"white"); d=ImageDraw.Draw(img)
    d.text((45,20),"关键页面低保真线框",font=font(36,True),fill="#17365D")
    screens=[("登录",(50,100,500,520),["系统名称","工号输入框","密码输入框","登录按钮","注册入口"]),
             ("辅导员工作台",(575,100,1025,520),["顶部身份与公告","当前采集批次","状态卡片","快捷功能","底部导航"]),
             ("管理工作台",(1100,100,1550,520),["统计指标","用户/批次 Tab","审核队列","公告管理","分析图表"]),
             ("信息填报",(50,620,500,1060),["批次标题","基础信息表单","工作经历列表","学习经历列表","保存/提交"]),
             ("AI 助手",(575,620,1025,1060),["画像摘要","建议卡片","提问输入区","对话消息","快捷问题"]),
             ("邮箱中心",(1100,620,1550,1060),["连接状态","收件箱列表","邮件详情","写信弹窗","发送状态"])]
    for title,xy,items in screens:
        d.rounded_rectangle(xy,radius=18,fill="#FFFFFF",outline="#2E74B5",width=4)
        x1,y1,x2,y2=xy; d.rectangle((x1,y1,x2,y1+55),fill="#E8EEF5"); d.text((x1+16,y1+12),title,font=font(24,True),fill="#17365D")
        y=y1+80
        for item in items:
            d.rounded_rectangle((x1+25,y,x2-25,y+48),radius=8,fill="#F2F4F7",outline="#C9D3DC",width=2)
            d.text((x1+40,y+10),item,font=font(18),fill="#444444"); y+=63
    path=ASSETS/"wireframes.png"; img.save(path); return path


def make_ui_pair(left_name, right_name, left_label, right_label, output_name):
    screen_dir = OUT / "screenshots"
    canvas = Image.new("RGB", (900, 1010), "#EEF1F4")
    draw = ImageDraw.Draw(canvas)
    for index, (name, label) in enumerate(((left_name, left_label), (right_name, right_label))):
        source = Image.open(screen_dir / f"{name}.png").convert("RGB")
        source.thumbnail((390, 844))
        x = 40 + index * 430
        draw.rounded_rectangle((x - 8, 75, x + 398, 935), radius=18, fill="white", outline="#C5D0D9", width=3)
        canvas.paste(source, (x, 85))
        draw.text((x, 24), label, font=font(25, True), fill="#17365D")
    path = ASSETS / output_name
    canvas.save(path)
    return path


def add_figure(doc, path, caption, width=6.25):
    p=doc.add_paragraph(); p.alignment=WD_ALIGN_PARAGRAPH.CENTER
    p.paragraph_format.keep_with_next = True
    p.add_run().add_picture(str(path), width=Inches(width))
    c=doc.add_paragraph(); c.alignment=WD_ALIGN_PARAGRAPH.CENTER; c.paragraph_format.space_after=Pt(8)
    set_font(c.add_run(caption),9,False,GRAY,True)


ARCH=make_architecture(); FLOW=make_flow(); ER=make_er()


def save(doc, name):
    path=OUT/name; doc.save(path); return path


def overall():
    doc=setup_doc("总体设计说明书","系统目标、范围、业务蓝图与质量要求")
    add_heading(doc,"1 项目概述",1); add_para(doc,"高校辅导员信息管理系统面向辅导员与学生工作管理人员，统一完成基础档案维护、周期性信息采集、审核留痕、通讯查询、公告触达、智能辅助和邮件协同。系统采用前后端分离单体架构，兼顾手机 H5 与 PC 管理工作台。")
    add_heading(doc,"1.1 建设目标",2); add_bullets(doc,["建立统一、可追溯的辅导员基础信息档案。","将批次采集、填报、审核、驳回和撤回形成闭环。","提供按学院、学历、政治面貌、校区等维度的管理统计。","通过 DeepSeek AI 提供画像、润色与问答，配置缺失时允许规则服务降级。","通过 QQ 邮箱和 OSS/本地存储扩展通知与文件能力。"])
    add_heading(doc,"1.2 用户与边界",2); add_table(doc,["角色","核心职责","权限边界"],[("辅导员","维护本人档案、填报批次、查询记录、使用 AI/邮箱","仅访问本人可写数据；可查询授权通讯信息"),("管理员","管理用户/批次/公告，审核填报和变更，查看统计","管理接口要求 ADMIN 角色"),("匿名用户","登录与注册","不能访问受保护业务接口")],[1700,3300,4360])
    add_heading(doc,"2 业务总体设计",1); add_figure(doc,FLOW,"图 1 信息采集与审核主流程")
    add_heading(doc,"2.1 核心业务规则",2); add_bullets(doc,["批次仅在 is_open=1 且当前时间位于起止时间内时可操作。","填报状态采用 1未填写、2审核中、3已通过、4驳回。","管理员通过或驳回必须形成状态变更；驳回记录保存原因。","档案变更通过 update_record 保存 JSON 变更内容和审批状态。","用户身份由 JWT 携带，角色权限在后端拦截器与接口逻辑中校验。"])
    add_heading(doc,"3 总体技术方案",1); add_figure(doc,ARCH,"图 2 系统总体逻辑架构")
    add_table(doc,["层次","选型","职责"],[("表现层","Vue 3、Vant 4、Vue Router、Axios","响应式页面、路由、接口封装、交互反馈"),("应用层","Spring Boot 2.7.18、Java、JWT","REST API、业务编排、校验、安全与监控"),("持久层","MyBatis-Plus、MySQL 8/H2","实体映射、查询、索引与事务"),("外部服务","DeepSeek、QQ SMTP/IMAP、阿里云 OSS","智能能力、邮件、对象存储"),("部署层","Docker Compose、Nginx、Cloudflare 临时隧道","容器编排、静态托管、反向代理")],[1600,3000,4760])
    doc.add_page_break(); add_heading(doc,"4 功能范围",1); add_table(doc,["模块","实现单元","总体能力"],MODULES,[1700,3600,4060])
    add_heading(doc,"5 非功能设计",1); add_table(doc,["维度","目标与措施"],[("安全性","JWT、密码摘要、输入清洗、安全响应头、限流、密钥环境变量化"),("性能","路由懒加载、静态压缩、前端缓存、数据库组合索引、连接池"),("可用性","健康检查、异常统一处理、服务自动重启、AI 可降级"),("兼容性","手机 H5 与 PC 宽屏布局；Chrome/Edge/现代移动浏览器"),("可维护性","统一 Result 响应、DTO/实体/Mapper 分层、CI 自动构建"),("可观测性","请求 traceId、访问日志、客户端异常上报、Actuator/Prometheus")],[1900,7460])
    doc.add_page_break(); add_heading(doc,"6 验收范围",1); add_steps(doc,["使用管理员和辅导员账号完成登录与权限验证。","完成开放批次的资料填写、提交、审核、驳回与再次提交。","验证通讯录、公告、统计和个人中心数据一致性。","在配置密钥后验证 DeepSeek、QQ 邮箱和 OSS；无密钥时验证友好提示。","执行 Maven 测试、前端生产构建和 GitHub Actions。"])
    return save(doc,"高校辅导员信息管理系统_总体设计.docx")


def architecture():
    doc=setup_doc("架构设计说明书","逻辑架构、部署架构、集成与安全设计")
    add_heading(doc,"1 架构目标与原则",1); add_bullets(doc,["以模块化单体满足当前规模，降低部署与运维复杂度。","保持前后端 API 契约清晰，外部服务通过配置解耦。","核心业务数据保持本地事务一致性，避免过早引入分布式事务。","所有密钥通过环境变量注入，不进入 Git 仓库。","为未来拆分 AI、通知和文件服务预留边界。"])
    add_heading(doc,"2 逻辑架构",1); add_figure(doc,ARCH,"图 1 系统逻辑架构")
    add_heading(doc,"2.1 前端架构",2); add_para(doc,"前端采用 Vue 3 单页应用。Router 维护 13 个业务路由并使用动态 import 懒加载；Axios 统一 baseURL、JWT 请求头与异常处理；Vant 提供移动端组件；AppLoader、networkActivity 和 routeLoading 统一展示加载状态；i18n 提供中英文展示文本；monitor 上报资源错误、接口错误和长任务。")
    add_heading(doc,"2.2 后端架构",2); add_para(doc,"后端采用 Spring Boot Web MVC。Controller 暴露 REST 接口，AuthService 与 AI Service 承载可复用业务，Mapper 通过 MyBatis-Plus 访问 8 张业务表。JwtInterceptor 处理身份，GlobalExceptionHandler 统一异常，RateLimitFilter 与 SecurityHeadersFilter 提供横切防护。部分复杂管理操作使用本地事务。")
    add_heading(doc,"2.3 模块依赖",2); add_table(doc,["模块","上游","下游/依赖"],[("认证","Vue 登录页","AuthService、UserMapper、JWT"),("档案","个人中心/填报页","User/WorkExp/StudyExp Mapper"),("采集审批","工作台/管理页","BatchRecord、CollectionBatch、User"),("AI","AI 页/工作台","DeepSeek API 或规则实现、档案数据"),("邮件","邮箱页","QQ SMTP/IMAP"),("上传","填报页","OSS SDK 或本地 uploads")],[1800,2600,4960])
    add_heading(doc,"3 运行与部署架构",1); add_table(doc,["节点/容器","端口","职责","依赖"],[("frontend/Nginx","80/443","静态资源与 /api 反向代理","backend"),("backend","8080","Spring Boot API","mysql、DeepSeek、QQ、OSS"),("mysql","3306（仅内网）","MySQL 8 持久化","数据卷"),("本地开发 Vue","8081","开发服务器与代理","backend"),("生产预览代理","8090","静态托管与 API 代理","backend")],[2200,1300,3300,2560])
    add_heading(doc,"4 数据架构",1); add_figure(doc,ER,"图 2 核心实体关系")
    add_para(doc,"核心数据围绕 user 聚合。batch_record 连接用户与采集批次；work_exp、study_exp 和 update_record 归属用户；announcement 与 dict 为相对独立的公共数据。MySQL 用于正式环境，H2 的 local profile 仅用于本地快速演示。")
    add_heading(doc,"5 外部集成",1); add_table(doc,["集成","协议/SDK","配置","失败策略"],[("DeepSeek","HTTPS REST","DEEPSEEK_API_KEY/BASE_URL/MODEL","返回明确错误；可切换 local-rule"),("QQ 邮箱","SMTPS 465、IMAPS 993","QQ_MAIL_USERNAME/AUTH_CODE","状态接口检测，超时与异常提示"),("阿里云 OSS","aliyun-sdk-oss","Endpoint/Bucket/AK/SK/BaseURL","未启用时写本地目录"),("Cloudflare Tunnel","QUIC/HTTPS","临时公网 URL","仅演示，无 SLA")],[1900,1900,3100,2460])
    add_heading(doc,"6 安全架构",1); add_bullets(doc,["JWT Secret、数据库密码和第三方密钥由环境变量注入。","密码使用摘要存储；登录响应不返回密码字段。","管理端 API 校验 ADMIN 角色，普通用户操作限定当前登录用户。","上传限制 MIME、扩展名与 10 MB 大小，并生成随机文件名。","启用 CSP、X-Frame-Options、nosniff 等安全响应头。","RateLimitFilter 对请求进行令牌桶限流，RequestTraceFilter 提供追踪标识。"])
    add_heading(doc,"7 架构决策与演进",1); add_table(doc,["决策","当前选择","理由/演进条件"],[("服务形态","模块化单体","当前 8 表、单团队、事务紧密；AI/通知可在压力出现后拆分"),("数据库","单 MySQL schema","保证审核事务与查询简单；服务拆分后再按数据所有权拆库"),("文件","OSS 优先/本地降级","生产可扩展，本地可运行"),("公网","临时隧道仅演示","正式使用需固定服务器、域名、HTTPS 和备份")],[1800,2600,4960])
    return save(doc,"高校辅导员信息管理系统_架构设计.docx")


def outline():
    doc=setup_doc("概要设计说明书","模块分解、接口轮廓、数据与界面概要")
    add_heading(doc,"1 设计范围",1); add_para(doc,"概要设计把总体目标分解为可实施的软件模块，明确模块职责、主要输入输出、接口分组、数据对象和运行边界，为详细设计与编码提供基线。")
    add_heading(doc,"2 功能模块分解",1); add_table(doc,["模块","实现单元","职责"],MODULES,[1700,3600,4060])
    add_heading(doc,"3 页面与导航概要",1); add_table(doc,["路由","页面","使用者","主要任务"],ROUTES,[1600,1900,1600,4260])
    add_heading(doc,"4 接口概要",1); add_para(doc,"所有业务接口统一挂载在 /api 下，返回 Result 结构（code、msg、data）。除登录、注册、健康检查等公开接口外，请求通过 Authorization 携带 JWT。")
    summary=[]
    for group in sorted(set(x[0] for x in APIS)):
        endpoints=[x for x in APIS if x[0]==group]
        summary.append((group,str(len(endpoints)),"；".join(x[2] for x in endpoints[:3])+(" 等" if len(endpoints)>3 else "")))
    add_table(doc,["接口域","数量","代表性路径"],summary,[1600,1000,6760])
    add_heading(doc,"5 数据概要",1); add_table(doc,["数据表","字段数","用途"],[(name,str(len(fields)),{"user":"用户与档案主数据","collection_batch":"采集批次","batch_record":"用户批次状态","work_exp":"工作经历","study_exp":"学习经历","update_record":"资料变更申请","announcement":"公告","dict":"基础字典"}[name]) for name,fields in TABLES.items()],[2400,1200,5760])
    add_heading(doc,"6 状态与异常概要",1); add_table(doc,["对象","状态","转换"],[("填报记录","1未填写、2审核中、3通过、4驳回","提交：1/4→2；审核：2→3/4；撤回：2→1"),("变更申请","1审核中、2通过、3驳回","提交→1；管理员审核→2/3"),("批次","is_open 0/1 + 起止时间","管理员维护开放标记和时间窗"),("公告","info/warn/urgent + is_top","管理员维护，前端按置顶和时间展示")],[1800,3200,4360])
    add_heading(doc,"7 配置概要",1); add_table(doc,["配置域","关键变量","默认/说明"],[("数据库","MYSQL_HOST/PORT/DATABASE/USERNAME/PASSWORD","127.0.0.1:3306/counselor_manage"),("AI","AI_PROVIDER/DEEPSEEK_API_KEY/BASE_URL/MODEL","默认 provider=deepseek，Key 为空时不可调用"),("邮箱","MAIL_ENABLED/QQ_MAIL_USERNAME/AUTH_CODE","默认关闭"),("OSS","OSS_ENABLED/ENDPOINT/BUCKET/AK/SK","默认关闭，本地存储降级"),("安全","JWT_SECRET、RATE_LIMIT_*","生产必须替换默认 Secret")],[1700,4100,3560])
    add_heading(doc,"8 关键设计约束",1); add_bullets(doc,["前端不得保存第三方服务密钥，所有外部调用由后端完成。","管理操作必须在后端进行角色校验，不能仅依赖前端路由隐藏。","正式环境使用 MySQL 和持久化卷；H2 仅用于 local profile。","数据库 schema.sql 当前包含初始化数据，生产部署前应更换默认账号密码。","临时公网隧道不作为正式生产 SLA 的组成部分。"])
    return save(doc,"高校辅导员信息管理系统_概要设计.docx")


def detailed():
    doc=setup_doc("详细设计说明书","接口、类、流程、校验、事务与配置细节")
    add_heading(doc,"1 后端详细设计",1)
    add_heading(doc,"1.1 请求处理链",2); add_steps(doc,["RequestTraceFilter 生成或透传 traceId 并记录耗时。","RateLimitFilter 执行令牌桶限流。","SecurityHeadersFilter 写入浏览器安全响应头。","JwtInterceptor 解析 Authorization，构造 LoginUser。","Controller 校验参数并编排 Service/Mapper。","GlobalExceptionHandler 将异常转换为统一 Result。"])
    add_heading(doc,"1.2 API 清单",2); add_table(doc,["域","方法","路径","说明"],APIS,[1200,1300,3900,2960],7.5)
    add_heading(doc,"2 核心流程详细设计",1)
    add_heading(doc,"2.1 登录",2); add_steps(doc,["根据 job_no 查询用户，不存在时返回认证失败。","使用 PasswordUtil 对输入密码摘要并比较。","使用 JwtUtil 生成携带用户 ID、工号和角色的令牌。","前端保存令牌，Axios 在后续请求中自动添加 Authorization。"])
    add_heading(doc,"2.2 填报与审核",2); add_figure(doc,FLOW,"图 1 填报与审核时序概览")
    add_bullets(doc,["提交前检查批次存在、开放状态和时间窗。","记录不存在时按用户与批次创建；存在时更新状态和提交时间。","管理员审核通过将状态置 3，驳回置 4 并写 reject_reason。","用户撤回仅允许对可撤回状态执行，并恢复到未填写状态。"])
    add_heading(doc,"2.3 档案变更",2); add_para(doc,"用户提交变更时，ChangeController 使用 ObjectMapper 将字段变化序列化为 JSON 存入 update_record。管理员通过时在事务中读取 JSON、更新 user 对应字段并将申请置为通过；任一步失败则回滚。")
    add_heading(doc,"2.4 AI 助手",2); add_para(doc,"AiAssistantService 定义画像报告、文本润色和对话接口。ai.provider=deepseek 时实例化 DeepSeekAiAssistantService，读取用户、工作经历、学习经历和批次记录构造上下文，通过 HTTPS 调用模型；ai.provider=local-rule 时使用规则实现，避免外部依赖。API Key 为空时必须返回可诊断错误，不能将 Key 传到前端。")
    add_heading(doc,"2.5 邮箱与上传",2); add_bullets(doc,["邮箱状态接口只返回是否启用和脱敏后的配置状态。SMTP 使用 465 SSL 发送，IMAP 使用 993 SSL 拉取收件箱。","上传限制为 JPEG/PNG/WebP/GIF/BMP 且不超过 10 MB；内容类型和扩展名双重校验；文件名使用 UUID。","OSS 开启时上传对象并返回公开地址；关闭时写入本地 uploads 目录。"])
    add_heading(doc,"3 前端详细设计",1); add_table(doc,["组件/工具","职责","关键设计"],[("router/index.js","13 个路由与导航守卫","动态 import、身份与角色跳转"),("api/index.js","API 函数集合","公告/工作台缓存，字典失败降级"),("request.js","Axios 实例","JWT、超时、统一错误处理"),("App.vue","全局框架","PC 侧栏/顶部栏、手机 H5 导航、加载层"),("i18n.js","国际化","响应式语言状态和展示值映射"),("monitor.js","客户端监控","资源错误、Promise、接口耗时、长任务")],[2100,2800,4460])
    add_heading(doc,"4 数据访问与事务",1); add_table(doc,["事务场景","涉及表","一致性要求"],[("删除用户","user、batch_record、work_exp、study_exp、update_record","先清理依赖再删除用户，失败整体回滚"),("通过变更","update_record、user","应用 JSON 变更与更新审批状态原子完成"),("注册","user","工号唯一检查与插入在同一事务"),("审核填报","batch_record","状态和驳回原因一致更新")],[2200,3200,3960])
    doc.add_page_break(); add_heading(doc,"5 校验与错误码约定",1); add_table(doc,["类别","处理"],[("参数错误","Bean Validation/显式校验，返回 code=400"),("未认证","JWT 缺失、无效或过期，返回 code=401"),("无权限","角色或数据归属不满足，返回 code=403"),("资源不存在","用户、批次、记录不存在，返回 code=404"),("业务冲突","重复工号、非法状态流转，返回可读业务消息"),("系统异常","记录 traceId，向前端返回通用消息，禁止泄露堆栈")],[2100,7260])
    doc.add_page_break(); add_heading(doc,"6 测试要点",1); add_bullets(doc,["认证成功/失败、JWT 过期、普通用户访问管理接口。","批次边界时间、关闭批次、重复提交、撤回与审核状态机。","档案变更 JSON 合法/非法字段和事务回滚。","上传类型伪造、超大文件、路径穿越和 OSS 失败降级。","DeepSeek/QQ 邮箱未配置、超时、认证失败和正常调用。","移动端 375 px、桌面端 1440 px 的主要路由与无重叠检查。"])
    return save(doc,"高校辅导员信息管理系统_详细设计.docx")


def prototype():
    doc=setup_doc("页面原型设计说明书","信息架构、响应式布局、真实页面截图与交互规范")
    add_heading(doc,"1 设计目标",1); add_para(doc,"界面服务于高校日常信息管理，强调清晰、克制、可扫描和重复操作效率。手机端保持 H5 单列流程，PC 端采用宽屏工作台；同一业务路由共享数据与交互语义。")
    add_heading(doc,"2 信息架构",1); add_table(doc,["路由","页面","角色","任务"],ROUTES,[1600,1900,1600,4260])
    add_heading(doc,"3 视觉与控件规范",1); add_table(doc,["要素","规范"],[("色彩","主色用于命令与选中状态；成功/警告/危险使用语义色；背景保持中性"),("字体","中文使用系统无衬线字体；页面标题、区块标题、正文三级层级"),("圆角","卡片和弹窗不超过 8 px；按钮按现有 Vant 体系"),("按钮","图标用于常见工具，文字用于明确命令；危险操作二次确认"),("表单","标签清晰，必填与错误就地提示，提交期间禁用并显示进度"),("反馈","Toast 用于轻反馈，Dialog 用于确认，空状态提供下一步动作"),("可访问性","触控目标不小于 44 px，文本与背景保持足够对比度")],[1900,7460])
    pairs = [
        make_ui_pair("mobile-login", "mobile-index", "登录页", "辅导员工作台", "ui-login-index.png"),
        make_ui_pair("mobile-form", "mobile-record", "个人信息填报", "信息审核记录", "ui-form-record.png"),
        make_ui_pair("mobile-contact", "mobile-mine", "通讯录", "个人中心", "ui-contact-mine.png"),
        make_ui_pair("mobile-ai", "mobile-mail", "AI 助手", "邮箱中心", "ui-ai-mail.png"),
    ]
    add_heading(doc,"4 真实页面截图",1)
    add_para(doc,"以下截图由 Playwright 在本地实际运行系统中采集：移动端视口 390×844，PC 端视口 1440×900。截图使用测试账号与测试数据，不包含任何 API Key、邮箱授权码或云服务密钥。")
    captions = ["图 1 登录页与辅导员工作台", "图 2 信息填报与审核记录", "图 3 通讯录与个人中心", "图 4 AI 助手与邮箱中心（本地演示环境未注入外部服务密钥）"]
    for pair, caption in zip(pairs, captions):
        doc.add_page_break(); add_figure(doc, pair, caption, 5.55)
    doc.add_page_break(); add_heading(doc,"4.1 PC 管理工作台",2)
    add_figure(doc, OUT/"screenshots"/"desktop-admin.png", "图 5 管理员 PC 工作台真实截图", 6.3)
    add_para(doc,"管理员页面在宽屏下展示统计指标、审核/变更/用户/批次/公告/统计标签页、筛选区和记录列表，适合重复审核与批量管理。")
    doc.add_page_break(); add_heading(doc,"4.2 PC 辅导员工作台",2)
    add_figure(doc, OUT/"screenshots"/"desktop-index.png", "图 6 辅导员 PC 工作台真实截图", 6.3)
    add_para(doc,"PC 工作台保留与手机端一致的批次与公告语义，通过侧栏和多列卡片提升宽屏信息密度。")
    doc.add_page_break(); add_heading(doc,"5 页面详细原型",1)
    details={
        "登录/注册":"居中身份面板；工号、密码和注册字段；登录成功按角色进入 /index 或 /admin；失败保留输入并提示原因。",
        "辅导员工作台":"顶部用户摘要与公告；展示当前批次、状态和期限；快捷入口指向档案、记录、AI、邮箱、地图。",
        "信息填报":"按基础信息、照片、工作经历、学习经历分区；经历支持增删改；底部固定保存/提交命令；驳回时展示原因。",
        "审批记录":"以批次为主线展示未填、审核中、通过、驳回状态；支持进入详情和符合条件时撤回。",
        "AI 助手":"画像摘要、建议卡片、文本润色和对话区；发送中显示状态；外部服务未配置时显示可操作提示。",
        "邮箱中心":"连接状态、收件箱、邮件详情和写信操作；凭据不展示；连接异常不阻塞其他业务。",
        "通讯录":"搜索、学院筛选、人员列表；详情页展示联系方式与公开经历；移动端支持快速拨号/邮件入口。",
        "个人中心":"展示与维护基础资料；敏感变更形成申请；图片上传展示进度和失败重试。",
        "管理工作台":"统计指标、用户/批次/审核/公告 Tab；表格支持筛选与分页；审核操作要求确认并填写驳回原因。",
    }
    for name, desc in details.items(): add_heading(doc,name,2); add_para(doc,desc)
    add_heading(doc,"6 响应式行为",1); add_table(doc,["断点/场景","布局行为"],[("手机 <= 767 px","单列内容、底部导航、弹窗接近全宽、表格转卡片/横向滚动"),("平板 768-1199 px","两列可用时适度并排，保留触控尺寸"),("桌面 >= 1200 px","侧栏 + 顶栏 + 主工作区，管理页使用高密度表格与筛选栏"),("弱网","顶部网络活动条、按钮防重复、请求错误可重试"),("加载","路由级和请求级加载状态尺寸稳定，避免布局跳动")],[2300,7060])
    add_heading(doc,"7 交互验收",1); add_bullets(doc,["所有路由可从导航或明确入口到达，浏览器后退行为正确。","手机端文字、按钮、表格和弹窗无溢出或遮挡。","提交、删除、审核等命令具备处理中、成功、失败状态。","空列表、无权限、接口错误和外部服务未配置均有完整界面。","管理员与辅导员登录后不会看到无权限的主导航入口。"])
    return save(doc,"高校辅导员信息管理系统_页面原型设计.docx")


def database():
    doc=setup_doc("数据库建模说明书","概念模型、逻辑模型、物理表、索引与数据治理")
    add_heading(doc,"1 建模目标与范围",1); add_para(doc,"数据库模型覆盖用户档案、采集批次、填报状态、工作经历、学习经历、资料变更、公告和字典 8 个实体。正式环境使用 MySQL 8.0、utf8mb4 和 utf8mb4_unicode_ci；H2 仅作为兼容 MySQL 语义的本地内存库。")
    add_heading(doc,"2 概念模型",1); add_figure(doc,ER,"图 1 核心实体关系图")
    add_bullets(doc,["一个用户可拥有多条工作经历、学习经历和变更申请。","用户与采集批次通过 batch_record 形成多对多业务关系。","公告和字典为公共参考数据，与核心事务弱耦合。","当前 schema 对 batch_record、work_exp、study_exp 声明外键；update_record.user_id 在逻辑上归属 user，但 SQL 未声明外键。"])
    add_heading(doc,"3 逻辑模型",1); add_table(doc,["实体","主键","外键/关联","业务含义"],[("user","id","-","账号、身份和基础档案"),("collection_batch","id","-","周期性信息采集任务"),("batch_record","id","user_id、batch_id","用户在批次中的状态"),("work_exp","id","user_id","工作与带教经历"),("study_exp","id","user_id","教育经历"),("update_record","id","user_id（逻辑）","档案变更审批"),("announcement","id","-","公告内容"),("dict","id","-","基础选项字典")],[2100,1300,2800,3160])
    doc.add_page_break(); add_heading(doc,"4 物理模型与字段字典",1)
    for name, fields in TABLES.items():
        if name in ("collection_batch", "announcement"):
            doc.add_page_break()
        add_heading(doc,f"4.{list(TABLES).index(name)+1} {name}",2)
        add_table(doc,["字段","类型","约束","说明"],fields,[2200,2200,1900,3060],8)
    doc.add_page_break(); add_heading(doc,"5 索引设计",1); add_table(doc,["索引","定义","用途"],INDEXES,[2600,4200,2560],8)
    add_heading(doc,"6 约束与完整性",1); add_table(doc,["规则","实现/建议"],[("用户账号唯一","user.job_no UNIQUE"),("参照完整性","batch_record/work_exp/study_exp 外键引用 user 或 collection_batch"),("批次记录唯一性","当前仅普通组合索引；建议增加 UNIQUE(user_id,batch_id) 防止重复"),("变更归属","建议为 update_record.user_id 增加外键并明确删除策略"),("时间合法性","应用层保证 start_time <= end_time、经历开始日期 <= 结束日期"),("枚举合法性","role、status、level 建议增加 CHECK 或由应用层集中校验"),("图片集合","life_imgs 当前逗号分隔，若需检索/排序建议拆分 user_image 子表")],[2400,6960])
    add_heading(doc,"7 状态与字典",1); add_table(doc,["域","值","含义"],[("user.role","ADMIN / COUNSELOR","管理员/辅导员"),("batch_record.status","1 / 2 / 3 / 4","未填写/审核中/已通过/驳回"),("update_record.status","1 / 2 / 3","审核中/通过/驳回"),("announcement.level","info / warn / urgent","普通/警告/紧急"),("collection_batch.is_open","0 / 1","关闭/开放"),("announcement.is_top","0 / 1","普通/置顶")],[2400,2600,4360])
    doc.add_page_break(); add_heading(doc,"8 数据安全与生命周期",1); add_bullets(doc,["数据库 3306 仅允许应用内网访问，不直接暴露公网。","生产账号遵循最小权限，禁止应用长期使用 root。","密码仅保存摘要；DeepSeek、QQ 邮箱和 OSS 密钥不入库。","每日全量备份并保留至少 7 个恢复点；重要变更前执行手工快照。","日志与备份中的手机号、邮箱等个人信息按学校制度控制访问。","删除用户前处理关联记录；建议优先采用停用/归档而非物理删除。"])
    add_heading(doc,"9 迁移与验证",1); add_steps(doc,["在空库执行 schema.sql，确认字符集为 utf8mb4。","校验 8 张表、14 个索引和外键创建成功。","导入数据时使用项目脚本或 mysql 重定向，避免 PowerShell 管道造成中文乱码。","执行行数、孤儿记录、重复 user_id+batch_id 和状态值检查。","启动后端并验证 /api/health 返回 database=mysql、status=UP。","执行备份恢复演练，记录恢复时间目标和恢复点目标。"])
    return save(doc,"高校辅导员信息管理系统_数据库建模.docx")


if __name__ == "__main__":
    paths=[overall(),architecture(),outline(),detailed(),prototype(),database()]
    for path in paths: print(path)
