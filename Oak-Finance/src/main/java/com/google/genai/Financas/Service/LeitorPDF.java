package com.google.genai.Financas.Service;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;

public class LeitorPDF {


    // Método para ler PDF diretamente de um InputStream (por exemplo, de um upload multipart)
    public static String lerTextoDoPDF(InputStream inputStream) throws IOException {
        try (PDDocument documento = PDDocument.load(inputStream)) {
            PDFTextStripper stripper = new PDFTextStripper();
            return stripper.getText(documento);
        }
    }
}
