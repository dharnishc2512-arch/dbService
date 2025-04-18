package com.shop.web.db.service;

import com.shop.web.db.entity.Product;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

@Service
public class ExcelToObjectService {
    public List<Product> parseExcelFile(InputStream inputStream) {
        List<Product> productList = new ArrayList<>();
        try (Workbook workbook = new XSSFWorkbook(inputStream)) {
            Sheet sheet = workbook.getSheetAt(0); // Read the first sheet
            Iterator<Row> rows = sheet.iterator();

            // Skip the header row
            if (rows.hasNext()) rows.next();

            while (rows.hasNext()) {
                Row currentRow = rows.next();
                Product product = new Product();

                product.setId(currentRow.getCell(1).getStringCellValue());
//                product.setProductCode(currentRow.getCell(1).getStringCellValue());
                product.setName(currentRow.getCell(3).getStringCellValue());
                product.setBrand(currentRow.getCell(9).getStringCellValue());
                product.setUnit(currentRow.getCell(13).getStringCellValue());
                product.setPrice(new BigDecimal(StringUtils.replace(currentRow.getCell(21).getStringCellValue(),",","")));
                if (StringUtils.isNotBlank(currentRow.getCell(15).getStringCellValue())) {
                    double quantity = Double.parseDouble(currentRow.getCell(15).getStringCellValue());
                    if (quantity < 0) {
                        quantity = 0;
                    }
                    product.setAvailableQuantity((int) quantity);
                }
                product.setAvailableQuantity(10);
                product.setLastUpdatedDateTime(LocalDateTime.now());

                productList.add(product);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return productList;
    }
}
