package com.comsanjuan.pagalo.TemplatePDF;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Environment;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import android.widget.Toast;

import com.comsanjuan.pagalo.Entidades.DetalleCargoCobranza;
import com.comsanjuan.pagalo.R;
import com.itextpdf.text.Document;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.Image;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.util.ArrayList;

public class CargoCobranzaPDF {

    private Context context;
    private String numeroDoc;
    private File pdfFile;
    private Document document;
    private PdfWriter pdfWriter;
    private Paragraph paragraph;
    private Double total = 0.0;
    private Font fTitle = new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD);
    private Font fSubTitle = new Font(Font.FontFamily.HELVETICA, 9, Font.NORMAL);
    private Font fText = new Font(Font.FontFamily.HELVETICA, 6, Font.NORMAL);
    private Font fHeader = new Font(Font.FontFamily.HELVETICA, 9, Font.NORMAL);

    public CargoCobranzaPDF(Context context, String numeroDoc) {
        this.context = context;
        this.numeroDoc = numeroDoc;
    }

    public void openDocument(){
        createFile();
        try {
            document = new Document(PageSize.A4, 30, 30, 10, 10);
            pdfWriter = PdfWriter.getInstance(document, new FileOutputStream(pdfFile));
            document.open();
        }
        catch (Exception exc){
            Toast.makeText(context, "Error en openDocument: " + exc.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void createFile(){
        try {
            String state = Environment.getExternalStorageState();
            if(Environment.MEDIA_MOUNTED.equals(state)){
                File folder = new File(Environment.getExternalStorageDirectory().toString(), "PDF");

                if (!folder.exists()){
                    folder.mkdirs();
                }
                pdfFile = new File(folder, numeroDoc+".pdf");

            }
        }catch (Exception exc){
            Toast.makeText(context, "Error en openDocument: " + exc.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    public void closeDocument(){
        document.close();
    }

    public void addMetaData(String title, String subject, String author){
        document.addTitle(title);
        document.addSubject(subject);
        document.addAuthor(author);
    }

    public void addTitles(String title, String subTitle, String fecha, String NombreResponsable, String fechaLiquidacion){
        try{
            paragraph = new Paragraph();
            addChildP(new Paragraph(title, fSubTitle));
            addChildP(new Paragraph("Generado: "+fecha, fSubTitle));
            addChildP(new Paragraph(subTitle, fTitle));
            paragraph.setSpacingAfter(20);

            addChildP2(new Paragraph("Liquidación Nº: " + numeroDoc, fSubTitle));
            addChildP2(new Paragraph("Fecha de liquidación: " + fechaLiquidacion, fSubTitle));
            addChildP2(new Paragraph("Cobrador: "+ NombreResponsable, fSubTitle));
            paragraph.setSpacingAfter(20);
            document.add(paragraph);
        }
        catch (Exception exc){
            Toast.makeText(context, "Error en addTitle: " + exc.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void addChildP(Paragraph childParagraph){
        childParagraph.setAlignment(Element.ALIGN_CENTER);
        paragraph.add(childParagraph);
    }

    private void addChildP2(Paragraph childParagraph){
        childParagraph.setAlignment(Element.ALIGN_LEFT);
        paragraph.add(childParagraph);
    }

    private void addChildP3(Paragraph childParagraph){
        childParagraph.setAlignment(Element.ALIGN_RIGHT);
        paragraph.add(childParagraph);
    }

    public void createTable(String[] header, ArrayList<DetalleCargoCobranza> detalleCargoCobranzas) {
        try {
            ArrayList<String[]> detalleCargoCobranzasString = new ArrayList<String[]>();
            for (int i = 0; i < detalleCargoCobranzas.size(); i++) {
                detalleCargoCobranzasString.add(new String[]{
                        detalleCargoCobranzas.get(i).getFechaEmision(),
                        detalleCargoCobranzas.get(i).getFechaEntrega(),
                        detalleCargoCobranzas.get(i).getNumeroComprobante(),
                        detalleCargoCobranzas.get(i).getNombreCliente(),
                        detalleCargoCobranzas.get(i).getFechaVencimiento(),
                        String.format("%,.2f", detalleCargoCobranzas.get(i).getTotal()),
                        String.format("%,.2f", detalleCargoCobranzas.get(i).getSaldo()),
                        String.format("%,.2f", detalleCargoCobranzas.get(i).getMontoCobrado()),
                        detalleCargoCobranzas.get(i).getDias().toString(),
                        String.format("%,.2f", detalleCargoCobranzas.get(i).getNuevoSaldo()),
                        detalleCargoCobranzas.get(i).getNumeroRecibo(),
                });
                total += detalleCargoCobranzas.get(i).getMontoCobrado();
            }
            paragraph = new Paragraph();
            PdfPTable pdfPTable = new PdfPTable(header.length);
            pdfPTable.setWidthPercentage(100);
            int[] medidaCelda = {6, 6, 7, 19, 6, 6, 6, 6, 4, 6, 6};
            pdfPTable.setWidths(medidaCelda);
            PdfPCell pdfPCell;
            for (int i = 0; i < header.length; i++) {
                pdfPCell = new PdfPCell(new Phrase(header[i], fHeader));
                pdfPCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                pdfPTable.addCell(pdfPCell);
            }
            for (int i = 0; i < detalleCargoCobranzas.size(); i++) {
                String row[] = detalleCargoCobranzasString.get(i);
                for (int j = 0; j < row.length; j++) {
                    pdfPCell = new PdfPCell(new Phrase(row[j], fText));
                    pdfPCell.setHorizontalAlignment(Element.ALIGN_LEFT);
                    pdfPCell.setFixedHeight(10);
                    pdfPCell.setBorder(Rectangle.NO_BORDER);
                    pdfPTable.addCell(pdfPCell);
                }
            }

            paragraph.add(pdfPTable);
            document.add(paragraph);
        }
        catch (Exception exc){
            Toast.makeText(context, "Error en createTable: " + exc.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    public void addFooter(){
        try {
            paragraph = new Paragraph();
            addChildP3(new Paragraph("TOTAL: " + String.format("%,.2f", total), fSubTitle));
            paragraph.setSpacingAfter(20);
            document.add(paragraph);

            paragraph = new Paragraph();
            addChildP(new Paragraph("------------------------------------------                     ------------------------------------------                      ------------------------------------------", fSubTitle));
            addChildP(new Paragraph("COBRADOR                                                      VB AUDITOR                                                        CAJERO", fSubTitle));
            paragraph.setSpacingAfter(30);
            document.add(paragraph);

            /*paragraph = new Paragraph();
            addChildP(new Paragraph("-----------------------------------------", fSubTitle));
            addChildP(new Paragraph("VB AUDITOR", fTitle));
            document.add(paragraph);*/
        } catch (Exception exc) {
            Toast.makeText(context, "Error en addFooter: " + exc.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    public void addLogo(){
        try {
            Bitmap bitmap = BitmapFactory.decodeResource(context.getResources(), R.drawable.logo_csjd);
            ByteArrayOutputStream stream = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, stream);
            Image imagen = Image.getInstance(stream.toByteArray());
            imagen.scaleToFit(60, 60);
            imagen.setAlignment(Element.ALIGN_LEFT);
            document.add(imagen);

        } catch (Exception exc){
            Toast.makeText(context, "Error en addLogo: " + exc.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    public void appViewPDF(){
        if (pdfFile.exists()){
            try {
            Intent intent = new Intent(Intent.ACTION_VIEW);

            Uri uri = FileProvider.getUriForFile(context, context.getApplicationContext().getPackageName() + ".provider", pdfFile);
            intent.setDataAndType(uri, "application/pdf");
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

            context.startActivity(intent);

            }catch (ActivityNotFoundException e){
                context.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=com.adobe.reader")));
                Toast.makeText(context, "No cuentas con una aplicación para visualizar PDF.", Toast.LENGTH_SHORT).show();
            }
            catch (Exception exc){
                Toast.makeText(context, "Error en appViewPDF: " + exc.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }
        else {
            Toast.makeText(context, "No se encontro el archivo. "+ pdfFile.getPath(), Toast.LENGTH_LONG).show();
        }
    }
}
