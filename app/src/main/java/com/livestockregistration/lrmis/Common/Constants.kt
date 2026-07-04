package com.livestockregistration.lrmis.Common

import java.text.SimpleDateFormat
import java.util.Locale

class Constants {
    object Main {
        var IS_DISTRICT_FIRST_TIME = false;
        var IS_HOME_SCREEN_FIRST_TIME = false;
        var LS_SPECIES_COUNT = 1;
        var DEFAULT_DATE = "01 JAN 1900";
        var PASS_CHIEF_LRMIS = "CHIEF_LRMIS";
        var PASS_OWNER_LRMIS = "OWNER_LRMIS";
        var PASS_SELECT_CATEGORY = "SELECT_CATEGORY";
        var PASS_LSO_UPDATE_ANIMAL_LIST = "LSO_UPDATE_ANIMAL_LIST";
        var PASS_LSO_UPDATE_LIST = "LSO_UPDATE_LIST";
        var PASS_CHIEF_LRMIS_NUMBER = "CHIEF_LRMIS_NUMBER";
        var PASS_OWNER_LRMIS_NUMBER = "OWNER_LRMIS_NUMBER";
        var PASS_LSOUPDATE_OBJ = "LSOUPDATE_OBJ";
        var PASS_VISIBILITY = "VISIBILITY";
        var PASS_HISTORY = "HISTORY";
        var PASS_AREA_ID = "AREA_ID";
        var PASS_DISTRICT_ID = "DISTRICT_ID";
        var PASS_NAME = "NAME";
        var PASS_ID_NUMBER = "ID_NUMBER";
        var PASS_PHONE_NUMBER = "PHONE_NUMBER";
        var PASS_USER_STATUS = "PASS_USER_STATUS";
        var PASS_USER_AGE_STATUS = "PASS_USER_AGE_STATUS";
        var PASS_LSO_RESPONSE = "LSO_RESPONSE";
        var PASS_GENDER = "PASS_GENDER";
        var PASS_DOB = "PASS_DOB";
        var PASS_SURNAME = "PASS_SURNAME";
        var PASS_ANIMAL_TRANSACTION_LIST = "ANIMAL_TRANSACTION_LIST";
        var MANUALLY = "MANUALLY";
        var HOME = "HOME";
        var STOCK_UPDATE = "STOCK_UPDATE";
        var PENDING = 0;
        var IN_UPLOADING = 1;
        var UPLOADED = 2;
        var IS_UPDATE = 1;
        var IS_MARKING = 2;
        var IS_BOTH = 3;
        var CLOSE = "close";
        var SAVE = "save";
        var MALE = "Male";
        var FEMALE = "Female";
        var ENTER_ANY_ONE_NUMBER = "Enter any one number";
        var UPDATE_ANY_ONE_LIVESTOCK_RECORD = "Update any one Livestock Record";
        var PLEASE_ENTER_AGE = "Please enter age"
        var PLEASE_ENTER_DESCRIPTION = "Please enter description"
        var PLEASE_ENTER_BABEISI_NO = "Please enter babeisi no"
        var PLEASE_ENTER_REASON = "Please enter Reason"
        var PLEASE_ENTER_Tlakana_Tsooana_No = "Please enter Tlakana-Tsooana Number"
        var PLEASE_SELECT_GENDER = "Please select gender"
        var PLEASE_SELECT_COLOR = "Please select color"
        var PLEASE_SELECT_DISTRICT = "Please select district"
        var PLEASE_SELECT_AGE = "The person should be 16 or above"
        var PLEASE_VALID_NAME = "Please Enter Valid Name"
        var PLEASE_VALID_SURNAME = "Please Enter Valid Surname"
        var PLEASE_VALID_SEX = "Please Select Valid Sex"
        var PLEASE_VALID_DOB = "Please Select Valid Birth Date"
        var PLEASE_SELECT_DISTRICT_AND_AREA = "Please select district and area"
        var PLEASE_ENTER_NAME = "Please enter name"
        var PLEASE_ENTER_ID_NUMBER = "Please enter ID number"
        var PLEASE_ENTER_PHONE_NUMBER = "Please enter phone number"
        var PLEASE_ENTER_VALID_ID_NUMBER = "Please enter valid ID number"
        var PLEASE_ENTER_VALID_PHONE_NUMBER = "Please enter valid phone number"
        var PLEASE_SELECT_LIVESTOCK_SPECIES = "Please select livestock species"
        var PLEASE_ENTER_LIVESTOCK_SPECIES_COUNT = "Please enter livestock species count"
        var PLEASE_SELECT_VALID_AGE = "Please select valid age"
        var PLEASE_SELECT_ANY_ONE_LIVESTOCK = "Please select any one Livestock"
        var ID_NUMBER_NOT_VERIFY = "ID number is not verified"
        var PLEASE_SELECT_MASTER_STOCK_REPORT = "Please Selected Master Stock Report"
        var FIRST_AND_SECOND_OWNER_SAME = "Selected first and second owner same"
        var FIRST_AND_SECOND_CHIEF_SAME = "Selected first and second chief same"
        var ENTER_PAGE_NO = "Please Enter Page Number"
        var SELECT_DATE = "Please Select Date"
        var ENTER_STOCK_BOOKLET_NO = "Please Enter Stock Booklet Number"
        var ENTER_MARK_ANY_ONE_SPECIES = "Please mark any one species"


        var DATE_FORMAT = SimpleDateFormat("dd MMM yyyy", Locale.US)
        var POD_FILTER_DATE_FORMAT = SimpleDateFormat("dd/MM/yyyy", Locale.US)

    }
}