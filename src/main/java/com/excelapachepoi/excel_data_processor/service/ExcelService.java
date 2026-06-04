package com.excelapachepoi.excel_data_processor.service;

import com.excelapachepoi.excel_data_processor.entity.User;
import com.excelapachepoi.excel_data_processor.exception.FileProcessingException;
import com.excelapachepoi.excel_data_processor.exception.InvalidDataException;
import com.excelapachepoi.excel_data_processor.repo.UserRepo;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor

public class ExcelService {

    private final UserRepo userRepository;


    //ham input mein excel file le rahe hai MultipartFile ke object mein
    //and output mein list of user return karke wo data db mein save kar rahe hain.
    public List<User> processExcel(MultipartFile file)
    {

        //Saare users yahan list mein store honge
        List<User> users = new ArrayList<>();


        //ye Excel file open kar raha hai matalab data read kar raha hai
        //Uploaded file ko read karta hai
        //.xlsx file ko Apache POI ke through open karta hai
        //file.getInputStream() → file ka data stream me convert
        try (Workbook workbook = new XSSFWorkbook(file.getInputStream())) {
           // ye First sheet/page ko read kar raha hai
            Sheet sheet = workbook.getSheetAt(0);

            /*Ye track karega:
            Kaunsi row chal rahi hai
            */
            int rowNumber = 0;

            //hwere Header map banan rahe.ye Column name(key) & column index(value) mapping store karega
            Map<String, Integer> headerMap = new HashMap<>();

            //Har row ko ek-ek karke read karega
            for (Row row : sheet)
            {

                //agar first row hai to sFirst row matlab header/column names skip hoga.
                //if (rowNumber++ == 0) continue;
                if (rowNumber++ == 0)
                {
                    //Har column read ho raha hai
                    for (Cell cell : row)
                    {
                        headerMap.put(
                                cell.getStringCellValue().toLowerCase().trim(),
                                cell.getColumnIndex()
                        );
                    }
                    validateHeaders(headerMap);
                    continue;//header row mila ab aage continue karo
                }
                //Har row ke liye ek user banega
                User user = new User();

                user.setName(getCellValue(row.getCell(headerMap.get("name"))));
                user.setEmail(getCellValue(row.getCell(headerMap.get("email"))));
                //user.setAge((int) row.getCell(2).getNumericCellValue());//Column 2 → Age
                Cell ageCell = row.getCell(headerMap.get("age"));
                if (ageCell != null)
                {
                    user.setAge((int) ageCell.getNumericCellValue());
                }

                /*user ko validate method ke pas bhej diya.jo humko field chahiye wo available hai kya nhi
                ye dekhne ke liye*/
                validateUser(user);

                //User list me add ho gaya
                users.add(user);
            }

            //db mein save kiya.
            userRepository.saveAll(users);

        }
        catch (Exception e)//Agar kuch bhi error aya to  → custom exception throw karo.
        {
            throw new FileProcessingException("Error processing Excel file");
        }

        //last mein list of user throw karo
        return users;
    }


    //Ye method cell ka value safely nikalta hai
    //Excel ka ek cell input me aa raha hai
    private String getCellValue(Cell cell)
    {
        //If Empty cell hoga to blank string return karo.
        if (cell == null) return "";

        return switch (cell.getCellType())//ye check kar raha hai Cell me data kis type ka hai.
        {
            case STRING -> cell.getStringCellValue();//agar cell me string hai to directly wo data lelo.
            case NUMERIC -> String.valueOf(cell.getNumericCellValue());//agar numeric hai to usko string mein convert karo.//25->"25"
            default -> "";//aur kuchh alag type hoga to emty string return karo.
        };
    }



    /*Check karega:
    name empty na ho
    age > 0 ho*/
    private void validateUser(User user) {

        if (user.getName() == null || user.getName().isEmpty()) {
            throw new InvalidDataException("Name cannot be empty");
        }

        if (user.getAge() <= 0) {
            throw new InvalidDataException("Age must be greater than 0");
        }
    }


    /*hum map mein first row ka matlab header row ke cells che data read krke
    coulmn ke name as key and index as value le rahe hai.to hume idhar wo check kr rahe
    hai kya usme hamko jo chahiye wo field/column hai kya*/
    private void validateHeaders(Map<String, Integer> headerMap) {

        List<String> requiredColumns = List.of("name", "email", "age");

        for (String col : requiredColumns)
        {
            if (!headerMap.containsKey(col))
            {
                throw new InvalidDataException("Missing column: " + col);
            }
        }
    }
}