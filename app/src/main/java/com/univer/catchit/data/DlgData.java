package com.univer.catchit.data;

/**
 * Created by hyojoong2 on 2018. 1. image_10..
 */

public class DlgData {

    public int dlgType;
    public int dlgBtnType;
    public String dlgDate;
    public String dlgFilePath;
    public int dlgPos = -1;
    public NetworkData selectData;


    public interface DLG_SELECT{
        int CONFIRM	=	1;
        int CANCEL	=	2;
        int CONFIRM2	=	3;
    }
    public interface DLG_TYPE{

    }
}
