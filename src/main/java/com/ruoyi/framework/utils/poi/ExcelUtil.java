package com.ruoyi.framework.utils.poi;

import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.alibaba.excel.metadata.data.ReadCellData;
import com.alibaba.excel.write.handler.CellWriteHandler;
import com.alibaba.excel.write.handler.context.CellWriteHandlerContext;
import com.ruoyi.framework.annotation.Excel;
import com.ruoyi.framework.annotation.Excels;
import com.ruoyi.framework.utils.DateUtils;
import com.ruoyi.framework.utils.StringUtils;

/**
 * 基于 EasyExcel 的 Excel 工具，兼容原 @Excel 注解语义
 * （支持 name/sort/type/dateFormat/readConverterExp/suffix/targetAttr/cellType/width；
 * 不再支持样式微调、combo 下拉、图片、多 sheet 合并等高级特性）
 *
 * @author ruoyi
 */
public class ExcelUtil<T>
{
    private static final Logger log = LoggerFactory.getLogger(ExcelUtil.class);

    private final Class<T> clazz;

    public ExcelUtil(Class<T> clazz)
    {
        this.clazz = clazz;
    }

    /** 列元数据：字段 + 注解 */
    private static class Meta
    {
        Field field;
        Excel excel;
    }

    /** 取导入/导出列（含父类字段，按 sort 排序） */
    private List<Meta> columns(boolean export)
    {
        List<Meta> cols = new ArrayList<>();
        for (Class<?> c = clazz; c != null && c != Object.class; c = c.getSuperclass())
        {
            for (Field f : c.getDeclaredFields())
            {
                List<Excel> annos = new ArrayList<>();
                Excels multi = f.getAnnotation(Excels.class);
                if (multi != null)
                {
                    annos.addAll(Arrays.asList(multi.value()));
                }
                else if (f.isAnnotationPresent(Excel.class))
                {
                    annos.add(f.getAnnotation(Excel.class));
                }
                for (Excel e : annos)
                {
                    boolean isExpCol = e.isExport() && e.type() != Excel.Type.IMPORT;
                    boolean isImpCol = e.type() != Excel.Type.EXPORT;
                    if ((export && isExpCol) || (!export && isImpCol))
                    {
                        Meta m = new Meta();
                        m.field = f;
                        m.excel = e;
                        f.setAccessible(true);
                        cols.add(m);
                    }
                }
            }
        }
        cols.sort((a, b) -> Integer.compare(a.excel.sort(), b.excel.sort()));
        return cols;
    }

    public void exportExcel(HttpServletResponse response, List<T> list, String sheetName)
    {
        try
        {
            List<Meta> cols = columns(true);
            List<List<String>> head = new ArrayList<>();
            for (Meta m : cols)
            {
                head.add(Collections.singletonList(m.excel.name()));
            }
            List<List<Object>> rows = new ArrayList<>();
            for (T item : list)
            {
                List<Object> row = new ArrayList<>(cols.size());
                for (Meta m : cols)
                {
                    row.add(formatValue(m, readValue(m, item)));
                }
                rows.add(row);
            }
            writeHeader(response, sheetName);
            try (OutputStream os = response.getOutputStream())
            {
                EasyExcel.write(os)
                        .autoCloseStream(false)
                        .head(head)
                        .registerWriteHandler(new ColumnWidthHandler(cols))
                        .sheet(sheetName)
                        .doWrite(rows);
            }
        }
        catch (Exception e)
        {
            log.error("导出Excel异常{}", e.getMessage());
        }
    }

    public void importTemplateExcel(HttpServletResponse response, String sheetName)
    {
        exportExcel(response, new ArrayList<>(), sheetName);
    }

    public List<T> importExcel(InputStream is)
    {
        List<T> ret = new ArrayList<>();
        List<Meta> cols = columns(false);
        Map<String, Integer> titleIndex = new HashMap<>();
        try
        {
            EasyExcel.read(is, new AnalysisEventListener<Map<Integer, String>>()
            {
                @Override
                public void invokeHead(Map<Integer, ReadCellData<?>> headMap, AnalysisContext context)
                {
                    for (Map.Entry<Integer, ReadCellData<?>> entry : headMap.entrySet())
                    {
                        if (entry.getValue().getStringValue() != null)
                        {
                            titleIndex.put(entry.getValue().getStringValue().trim(), entry.getKey());
                        }
                    }
                }

                @Override
                public void invoke(Map<Integer, String> row, AnalysisContext context)
                {
                    try
                    {
                        T item = clazz.newInstance();
                        boolean any = false;
                        for (Meta m : cols)
                        {
                            Integer idx = titleIndex.get(m.excel.name());
                            if (idx == null)
                            {
                                continue;
                            }
                            String v = row.get(idx);
                            if (StringUtils.isEmpty(v))
                            {
                                continue;
                            }
                            Object parsed = parseValue(m, v.trim());
                            if (parsed != null)
                            {
                                m.field.set(item, parsed);
                                any = true;
                            }
                        }
                        if (any)
                        {
                            ret.add(item);
                        }
                    }
                    catch (Exception e)
                    {
                        log.error("导入解析行失败: {}", e.getMessage());
                    }
                }

                @Override
                public void doAfterAllAnalysed(AnalysisContext context)
                {
                }
            }).autoCloseStream(false).sheet().headRowNumber(1).doRead();
        }
        catch (Exception e)
        {
            log.error("导入Excel异常{}", e.getMessage());
        }
        return ret;
    }

    /** 读字段值，targetAttr 走嵌套属性（如 dept.deptName） */
    private Object readValue(Meta m, Object item) throws Exception
    {
        Object v = m.field.get(item);
        if (StringUtils.isNotEmpty(m.excel.targetAttr()))
        {
            for (String attr : StringUtils.split(m.excel.targetAttr(), "."))
            {
                if (v == null)
                {
                    return null;
                }
                Field target = findField(v.getClass(), attr);
                target.setAccessible(true);
                v = target.get(v);
            }
        }
        return v;
    }

    private static Field findField(Class<?> c, String name) throws NoSuchFieldException
    {
        for (Class<?> k = c; k != null && k != Object.class; k = k.getSuperclass())
        {
            try
            {
                return k.getDeclaredField(name);
            }
            catch (NoSuchFieldException ignored)
            {
            }
        }
        throw new NoSuchFieldException(name);
    }

    /** 值 -> 单元格文本/数字 */
    private Object formatValue(Meta m, Object v)
    {
        if (v == null)
        {
            return m.excel.defaultValue();
        }
        if (m.excel.cellType() == Excel.ColumnType.NUMERIC && v instanceof Number)
        {
            return v;
        }
        String text;
        if (v instanceof Date)
        {
            String format = StringUtils.isNotEmpty(m.excel.dateFormat()) ? m.excel.dateFormat() : "yyyy-MM-dd";
            text = DateUtils.parseDateToStr(format, (Date) v);
        }
        else
        {
            text = String.valueOf(v);
        }
        if (StringUtils.isNotEmpty(m.excel.readConverterExp()))
        {
            for (String kvp : StringUtils.splitByWholeSeparator(m.excel.readConverterExp(), m.excel.separator()))
            {
                String[] kv = StringUtils.split(kvp, "=");
                if (kv.length == 2 && kv[0].equals(text))
                {
                    text = kv[1];
                    break;
                }
            }
        }
        return text + m.excel.suffix();
    }

    /** 单元格文本 -> 字段值，readConverterExp 反查（“男”->"0"，未匹配则原样） */
    private Object parseValue(Meta m, String v)
    {
        if (StringUtils.isNotEmpty(m.excel.readConverterExp()))
        {
            for (String kvp : StringUtils.splitByWholeSeparator(m.excel.readConverterExp(), m.excel.separator()))
            {
                String[] kv = StringUtils.split(kvp, "=");
                if (kv.length == 2 && kv[1].equals(v))
                {
                    v = kv[0];
                    break;
                }
            }
        }
        // 数字单元格读出来可能带 .0
        if (v.matches("-?\\d+\\.0"))
        {
            v = v.substring(0, v.indexOf('.'));
        }
        Class<?> t = m.field.getType();
        if (Date.class.isAssignableFrom(t))
        {
            return DateUtils.parseDate(v);
        }
        if (t == Long.class || t == long.class)
        {
            return Long.valueOf(v);
        }
        if (t == Integer.class || t == int.class)
        {
            return Integer.valueOf(v);
        }
        if (t == Double.class || t == double.class)
        {
            return Double.valueOf(v);
        }
        if (t == Boolean.class || t == boolean.class)
        {
            return "true".equalsIgnoreCase(v) || "Y".equalsIgnoreCase(v);
        }
        return v;
    }

    private void writeHeader(HttpServletResponse response, String sheetName) throws Exception
    {
        response.reset();
        response.setCharacterEncoding("UTF-8");
        String fileName = URLEncoder.encode(sheetName + "_" + DateUtils.dateTimeNow(), "UTF-8").replaceAll("\\+", "%20");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet;charset=UTF-8");
    }

    /** 按 @Excel.width 设置列宽 */
    private static class ColumnWidthHandler implements CellWriteHandler
    {
        private final List<Meta> cols;

        ColumnWidthHandler(List<Meta> cols)
        {
            this.cols = cols;
        }

        @Override
        public void afterCellDispose(CellWriteHandlerContext context)
        {
            if (Boolean.TRUE.equals(context.getHead()))
            {
                Integer col = context.getColumnIndex();
                if (col != null && col < cols.size())
                {
                    context.getWriteSheetHolder().getSheet().setColumnWidth(col,
                            (int) (cols.get(col).excel.width() * 256));
                }
            }
        }
    }
}
