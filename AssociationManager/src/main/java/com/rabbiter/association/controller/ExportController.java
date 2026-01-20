package com.rabbiter.association.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.BaseFont;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import com.rabbiter.association.dao.*;
import com.rabbiter.association.entity.*;
import com.rabbiter.association.msg.R;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import javax.servlet.http.HttpServletResponse;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * 数据导出控制器
 */
@Controller
@RequestMapping("/export")
public class ExportController extends BaseController {

    private static final Logger Log = LoggerFactory.getLogger(ExportController.class);

    @Autowired
    private MembersDao membersDao;

    @Autowired
    private UsersDao usersDao;

    @Autowired
    private TeamsDao teamsDao;

    @Autowired
    private ActivitiesDao activitiesDao;

    @Autowired
    private ActiveLogsDao activeLogsDao;

    /**
     * 导出社团成员名单 - Excel
     */
    @GetMapping("/members/excel")
    public void exportMembersExcel(String teamId, HttpServletResponse response) {
        try {
            Teams team = teamsDao.selectById(teamId);
            String teamName = team != null ? team.getName() : "社团";

            QueryWrapper<Members> wrapper = new QueryWrapper<>();
            wrapper.eq("team_id", teamId);
            List<Members> members = membersDao.selectList(wrapper);

            Workbook workbook = new XSSFWorkbook();
            Sheet sheet = workbook.createSheet("成员名单");

            sheet.setColumnWidth(0, 4000);
            sheet.setColumnWidth(1, 5000);
            sheet.setColumnWidth(2, 3000);
            sheet.setColumnWidth(3, 3000);
            sheet.setColumnWidth(4, 5000);
            sheet.setColumnWidth(5, 6000);

            CellStyle titleStyle = workbook.createCellStyle();
            titleStyle.setAlignment(HorizontalAlignment.CENTER);
            org.apache.poi.ss.usermodel.Font titleFont = workbook.createFont();
            titleFont.setBold(true);
            titleFont.setFontHeightInPoints((short) 16);
            titleStyle.setFont(titleFont);

            CellStyle headerStyle = workbook.createCellStyle();
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            org.apache.poi.ss.usermodel.Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);

            CellStyle dataStyle = workbook.createCellStyle();
            dataStyle.setAlignment(HorizontalAlignment.CENTER);

            Row titleRow = sheet.createRow(0);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue(teamName + " - 成员名单");
            titleCell.setCellStyle(titleStyle);
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 5));

            Row headerRow = sheet.createRow(1);
            String[] headers = {"序号", "姓名", "性别", "年龄", "联系电话", "加入时间"};
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            int rowNum = 2;
            int index = 1;
            for (Members member : members) {
                Users user = usersDao.selectById(member.getUserId());
                if (user != null) {
                    Row row = sheet.createRow(rowNum++);
                    row.createCell(0).setCellValue(index++);
                    row.createCell(1).setCellValue(user.getName());
                    row.createCell(2).setCellValue(user.getGender());
                    row.createCell(3).setCellValue(user.getAge() != null ? user.getAge() : 0);
                    row.createCell(4).setCellValue(user.getPhone());
                    row.createCell(5).setCellValue(member.getCreateTime());
                }
            }

            String fileName = teamName + "_成员名单_" + new SimpleDateFormat("yyyyMMdd").format(new Date()) + ".xlsx";
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment; filename=" + URLEncoder.encode(fileName, "UTF-8"));

            OutputStream os = response.getOutputStream();
            workbook.write(os);
            os.flush();
            os.close();
            workbook.close();

            Log.info("导出成员名单Excel成功，社团：{}", teamName);
        } catch (Exception e) {
            Log.error("导出Excel失败", e);
        }
    }

    /**
     * 导出活动报表 - PDF
     */
    @GetMapping("/activity/pdf")
    public void exportActivityPdf(String activityId, HttpServletResponse response) {
        try {
            Activities activity = activitiesDao.selectById(activityId);
            if (activity == null) return;

            Teams team = teamsDao.selectById(activity.getTeamId());
            String teamName = team != null ? team.getName() : "未知社团";

            QueryWrapper<ActiveLogs> wrapper = new QueryWrapper<>();
            wrapper.eq("active_id", activityId);
            List<ActiveLogs> logs = activeLogsDao.selectList(wrapper);

            String fileName = activity.getName() + "_活动报表_" + new SimpleDateFormat("yyyyMMdd").format(new Date()) + ".pdf";
            response.setContentType("application/pdf");
            response.setHeader("Content-Disposition", "attachment; filename=" + URLEncoder.encode(fileName, "UTF-8"));

            Document document = new Document(PageSize.A4);
            PdfWriter.getInstance(document, response.getOutputStream());
            document.open();

            BaseFont bfChinese = BaseFont.createFont("STSong-Light", "UniGB-UCS2-H", BaseFont.NOT_EMBEDDED);
            com.itextpdf.text.Font pdfTitleFont = new com.itextpdf.text.Font(bfChinese, 18, com.itextpdf.text.Font.BOLD);
            com.itextpdf.text.Font pdfHeaderFont = new com.itextpdf.text.Font(bfChinese, 12, com.itextpdf.text.Font.BOLD);
            com.itextpdf.text.Font pdfNormalFont = new com.itextpdf.text.Font(bfChinese, 10, com.itextpdf.text.Font.NORMAL);

            Paragraph title = new Paragraph(activity.getName() + " - 活动报表", pdfTitleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(20);
            document.add(title);

            document.add(new Paragraph("活动信息", pdfHeaderFont));
            document.add(new Paragraph("活动名称：" + activity.getName(), pdfNormalFont));
            document.add(new Paragraph("所属社团：" + teamName, pdfNormalFont));
            document.add(new Paragraph("活动时间：" + activity.getActiveTime(), pdfNormalFont));
            document.add(new Paragraph(" "));

            document.add(new Paragraph("参与统计", pdfHeaderFont));
            document.add(new Paragraph("报名人数：" + activity.getTotal(), pdfNormalFont));
            document.add(new Paragraph("实际参与：" + logs.size(), pdfNormalFont));
            int rate = activity.getTotal() > 0 ? (int) Math.round(logs.size() * 100.0 / activity.getTotal()) : 0;
            document.add(new Paragraph("参与率：" + rate + "%", pdfNormalFont));
            document.add(new Paragraph(" "));

            document.add(new Paragraph("参与者名单", pdfHeaderFont));
            
            if (!logs.isEmpty()) {
                PdfPTable table = new PdfPTable(4);
                table.setWidthPercentage(100);
                table.setSpacingBefore(10);

                String[] pdfHeaders = {"序号", "姓名", "联系电话", "参与时间"};
                for (String header : pdfHeaders) {
                    PdfPCell cell = new PdfPCell(new Phrase(header, pdfHeaderFont));
                    cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                    cell.setBackgroundColor(BaseColor.LIGHT_GRAY);
                    cell.setPadding(5);
                    table.addCell(cell);
                }

                int idx = 1;
                for (ActiveLogs log : logs) {
                    Users user = usersDao.selectById(log.getUserId());
                    if (user != null) {
                        table.addCell(new PdfPCell(new Phrase(String.valueOf(idx++), pdfNormalFont)));
                        table.addCell(new PdfPCell(new Phrase(user.getName(), pdfNormalFont)));
                        table.addCell(new PdfPCell(new Phrase(user.getPhone(), pdfNormalFont)));
                        table.addCell(new PdfPCell(new Phrase(log.getCreateTime(), pdfNormalFont)));
                    }
                }
                document.add(table);
            }

            document.add(new Paragraph(" "));
            Paragraph footer = new Paragraph("报表生成时间：" + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()), pdfNormalFont);
            footer.setAlignment(Element.ALIGN_RIGHT);
            document.add(footer);

            document.close();
            Log.info("导出活动报表PDF成功，活动：{}", activity.getName());
        } catch (Exception e) {
            Log.error("导出PDF失败", e);
        }
    }

    /**
     * 导出所有用户 - Excel
     */
    @GetMapping("/users/excel")
    public void exportUsersExcel(HttpServletResponse response) {
        try {
            List<Users> users = usersDao.selectList(null);

            Workbook workbook = new XSSFWorkbook();
            Sheet sheet = workbook.createSheet("用户列表");

            CellStyle headerStyle = workbook.createCellStyle();
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            org.apache.poi.ss.usermodel.Font excelHeaderFont = workbook.createFont();
            excelHeaderFont.setBold(true);
            headerStyle.setFont(excelHeaderFont);

            Row headerRow = sheet.createRow(0);
            String[] headers = {"序号", "用户名", "姓名", "性别", "年龄", "联系电话", "用户类型", "注册时间"};
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            String[] typeNames = {"系统管理员", "社团管理员", "普通用户"};
            int rowNum = 1;
            int index = 1;
            for (Users user : users) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(index++);
                row.createCell(1).setCellValue(user.getUserName());
                row.createCell(2).setCellValue(user.getName());
                row.createCell(3).setCellValue(user.getGender());
                row.createCell(4).setCellValue(user.getAge() != null ? user.getAge() : 0);
                row.createCell(5).setCellValue(user.getPhone());
                row.createCell(6).setCellValue(typeNames[user.getType()]);
                row.createCell(7).setCellValue(user.getCreateTime());
            }

            String fileName = "用户列表_" + new SimpleDateFormat("yyyyMMdd").format(new Date()) + ".xlsx";
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment; filename=" + URLEncoder.encode(fileName, "UTF-8"));

            OutputStream os = response.getOutputStream();
            workbook.write(os);
            os.flush();
            os.close();
            workbook.close();

            Log.info("导出用户列表Excel成功");
        } catch (Exception e) {
            Log.error("导出Excel失败", e);
        }
    }

    /**
     * 导出社团列表 - Excel
     */
    @GetMapping("/teams/excel")
    public void exportTeamsExcel(HttpServletResponse response) {
        try {
            List<Teams> teams = teamsDao.selectList(null);

            Workbook workbook = new XSSFWorkbook();
            Sheet sheet = workbook.createSheet("社团列表");

            CellStyle headerStyle = workbook.createCellStyle();
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            org.apache.poi.ss.usermodel.Font teamHeaderFont = workbook.createFont();
            teamHeaderFont.setBold(true);
            headerStyle.setFont(teamHeaderFont);

            Row headerRow = sheet.createRow(0);
            String[] headers = {"序号", "社团名称", "成员数量", "社团团长", "创建时间"};
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            int rowNum = 1;
            int index = 1;
            for (Teams team : teams) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(index++);
                row.createCell(1).setCellValue(team.getName());
                row.createCell(2).setCellValue(team.getTotal() != null ? team.getTotal() : 0);
                Users manager = usersDao.selectById(team.getManager());
                row.createCell(3).setCellValue(manager != null ? manager.getName() : "");
                row.createCell(4).setCellValue(team.getCreateTime());
            }

            String fileName = "社团列表_" + new SimpleDateFormat("yyyyMMdd").format(new Date()) + ".xlsx";
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment; filename=" + URLEncoder.encode(fileName, "UTF-8"));

            OutputStream os = response.getOutputStream();
            workbook.write(os);
            os.flush();
            os.close();
            workbook.close();

            Log.info("导出社团列表Excel成功");
        } catch (Exception e) {
            Log.error("导出Excel失败", e);
        }
    }
}
