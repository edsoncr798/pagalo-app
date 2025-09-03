package com.comsanjuan.pagalo;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.AsyncTask;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;

import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.CalendarView;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

import com.comsanjuan.pagalo.Adaptadores.AdaCargoCobranza;
import com.comsanjuan.pagalo.Adaptadores.AdaNoValidos;
import com.comsanjuan.pagalo.Entidades.DocumentoLiquidar;
import com.comsanjuan.pagalo.Entidades.DocumentoNoValido;
import com.comsanjuan.pagalo.Entidades.MiCargoCobranza;
import com.comsanjuan.pagalo.Entidades.ResumenCargoCobranza;
import com.comsanjuan.pagalo.Entidades.Validar;
import com.getbase.floatingactionbutton.FloatingActionButton;
import com.getbase.floatingactionbutton.FloatingActionsMenu;
import com.google.gson.Gson;

import org.ksoap2.SoapEnvelope;
import org.ksoap2.serialization.SoapObject;
import org.ksoap2.serialization.SoapPrimitive;
import org.ksoap2.serialization.SoapSerializationEnvelope;
import org.ksoap2.transport.HttpTransportSE;

import java.io.IOException;
import java.net.SocketTimeoutException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import androidx.activity.OnBackPressedCallback;

public class LiquidacionesActivity extends AppCompatActivity {
    private AlertDialog alertDialog, ProgressDialog;
    private View viewDialogo;

    private int OpcionDialogo;
    private String PKIDResponsable, NombreResponsable, FechaSeleccionada;
    private TextView txtNombreResponsable, txtDialogoCabecera, txtDialogoMensaje, txtVersion;
    private RecyclerView RvLiquidaciones;
    private FloatingActionsMenu fabMenu;
    private FloatingActionButton fabNuevaLiquidacion, fabEnviarLiquidacion, fabImprimirLiquidacion;
    private Button btnDialogoAceptar, btnDialogoCancelar;
    private ArrayList<DocumentoLiquidar> UnionLiquidacionGuardar;

    private SharedPreferences sharedPreferencesEfectivo, sharedPreferencesDeposito, sharedPreferencesCheque, sharedPreferencesChequeDiferido, sharedPreferencesContadoCE;
    private String LiquidacionEfectivoListJsonString, LiquidacionDepositoListJsonString, LiquidacionChequeListJsonString, LiquidacionChequeDiferidoListJsonString, LiquidacionContadoCEListJsonString;
    private ArrayList<DocumentoLiquidar> liquidarArrayList = new ArrayList<>();
    private Gson gson = new Gson();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_liquidaciones);

        getOnBackPressedDispatcher().addCallback(new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                OpcionDialogo = 1;
                txtDialogoCabecera.setText("Aviso");
                txtDialogoMensaje.setText("La aplicación se cerrará. ¿Estás seguro que desea continuar?");
                alertDialog.show();
            }
        });

        txtNombreResponsable = findViewById(R.id.txtLiquiResumenResponsable);
        RvLiquidaciones = findViewById(R.id.rvLiquidacion);
        fabNuevaLiquidacion = findViewById(R.id.FabLiquidacionAgregar);
        fabEnviarLiquidacion = findViewById(R.id.FabLiquidacionEnviarTodo);
        fabImprimirLiquidacion = findViewById(R.id.FabLiquidacionImprimir);
        fabMenu = findViewById(R.id.LiquidacionFabMenu);
        txtVersion = findViewById(R.id.txtLiquiVersion);
        txtVersion.setText("Versión : " + BuildConfig.VERSION_NAME);

        Bundle bundle = getIntent().getExtras();
        PKIDResponsable = bundle.getString("PKIDVendedor");
        NombreResponsable = bundle.getString("NombreVendedor");

        txtNombreResponsable.setText(NombreResponsable);

        fabNuevaLiquidacion.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                fabMenu.collapse();
                Intent intent = new Intent(LiquidacionesActivity.this, MainActivity.class);
                intent.putExtra("PKIDResponsable", PKIDResponsable);
                startActivity(intent);
            }
        });

        fabEnviarLiquidacion.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                fabMenu.collapse();
                OpcionDialogo = 4;
                txtDialogoCabecera.setText("Aviso");
                txtDialogoMensaje.setText("¿Estás seguro que deseas enviar la liquidación de cobranza?");
                alertDialog.show();
            }
        });

        fabImprimirLiquidacion.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                fabMenu.collapse();
                MostrarDialogoBusqueda();
            }
        });

        AlertDialog.Builder builderDialogo = new AlertDialog.Builder(LiquidacionesActivity.this);
        LayoutInflater layoutInflater = getLayoutInflater();
        viewDialogo = layoutInflater.inflate(R.layout.dialogo_aceptar_cancelar, null);
        builderDialogo.setView(viewDialogo);
        alertDialog = builderDialogo.create();
        alertDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        txtDialogoCabecera = viewDialogo.findViewById(R.id.txtDialogoCabecera);
        txtDialogoMensaje = viewDialogo.findViewById(R.id.txtDialogoMensaje);
        btnDialogoAceptar = viewDialogo.findViewById(R.id.btnDialogoAceptar);
        btnDialogoCancelar = viewDialogo.findViewById(R.id.btnDialogoCancelar);
        btnDialogoCancelar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                alertDialog.dismiss();
            }
        });
        btnDialogoAceptar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                switch (OpcionDialogo){
                    case 1:
                        LiquidacionesActivity.super.finish();
                        Intent intent = new Intent(LiquidacionesActivity.this, LoginActivity.class);
                        startActivity(intent);
                        break;
                    case 2:
                        alertDialog.dismiss();
                        break;
                    case 3:
                        alertDialog.dismiss();
                        new RegistrarCargoCobranza(UnionLiquidacionGuardar).execute();
                        break;
                    case 4:
                        alertDialog.dismiss();
                        if (LiquidacionEfectivoListJsonString.equals("")&&
                                LiquidacionDepositoListJsonString.equals("")&&
                                LiquidacionChequeListJsonString.equals("")&&
                                LiquidacionChequeDiferidoListJsonString.equals("")&&
                                LiquidacionContadoCEListJsonString.equals("")){
                            OpcionDialogo = 2;
                            txtDialogoCabecera.setText("Aviso");
                            txtDialogoMensaje.setText("Aún no tiene ninguna liquidación creada.");
                            alertDialog.show();
                        }
                        else{
                            new ValidarComprobantes().execute();
                        }
                        break;
                }
            }
        });

        AlertDialog.Builder builderProgressDialog = new AlertDialog.Builder(LiquidacionesActivity.this);
        LayoutInflater layoutInflaterProgressDialog = getLayoutInflater();
        View viewProgressBar = layoutInflaterProgressDialog.inflate(R.layout.progresbar_circular, null);
        builderProgressDialog.setView(viewProgressBar).setCancelable(false);
        ProgressDialog = builderProgressDialog.create();
    }

    private void RefrescarRvLiquidaciones(){
        sharedPreferencesEfectivo = getApplicationContext().getSharedPreferences("DocLiquidarEfectivoInfo", MODE_PRIVATE);
        sharedPreferencesDeposito = getApplicationContext().getSharedPreferences("DocLiquidarDepesitoInfo", MODE_PRIVATE);
        sharedPreferencesCheque = getApplicationContext().getSharedPreferences("DocLiquidarChequeInfo", MODE_PRIVATE);
        sharedPreferencesChequeDiferido = getApplicationContext().getSharedPreferences("DocLiquidarChequeDiferidoInfo", MODE_PRIVATE);
        sharedPreferencesContadoCE = getApplicationContext().getSharedPreferences("DocLiquidarContadoCEInfo", MODE_PRIVATE);
        LiquidacionEfectivoListJsonString = sharedPreferencesEfectivo.getString("Efectivo_Info", "");
        LiquidacionDepositoListJsonString = sharedPreferencesDeposito.getString("Deposito_Info", "");
        LiquidacionChequeListJsonString = sharedPreferencesCheque.getString("Cheque_Info", "");
        LiquidacionChequeDiferidoListJsonString = sharedPreferencesChequeDiferido.getString("ChequeDiferido_Info", "");
        LiquidacionContadoCEListJsonString = sharedPreferencesContadoCE.getString("ContadoCE_Info", "");
        ArrayList<DocumentoLiquidar> UnionArraylist = new ArrayList<>();
        if (!LiquidacionEfectivoListJsonString.equals("")){
            DocumentoLiquidar fromJson[] = gson.fromJson(LiquidacionEfectivoListJsonString, DocumentoLiquidar[].class);
            liquidarArrayList = new ArrayList<DocumentoLiquidar>(Arrays.asList(fromJson));
            UnionArraylist.addAll(liquidarArrayList);
        }
        if (!LiquidacionDepositoListJsonString.equals("")){
            DocumentoLiquidar fromJson[] = gson.fromJson(LiquidacionDepositoListJsonString, DocumentoLiquidar[].class);
            liquidarArrayList = new ArrayList<DocumentoLiquidar>(Arrays.asList(fromJson));
            UnionArraylist.addAll(liquidarArrayList);
        }
        if (!LiquidacionChequeListJsonString.equals("")){
            DocumentoLiquidar fromJson[] = gson.fromJson(LiquidacionChequeListJsonString, DocumentoLiquidar[].class);
            liquidarArrayList = new ArrayList<DocumentoLiquidar>(Arrays.asList(fromJson));
            UnionArraylist.addAll(liquidarArrayList);
        }
        if (!LiquidacionChequeDiferidoListJsonString.equals("")){
            DocumentoLiquidar fromJson[] = gson.fromJson(LiquidacionChequeDiferidoListJsonString, DocumentoLiquidar[].class);
            liquidarArrayList = new ArrayList<DocumentoLiquidar>(Arrays.asList(fromJson));
            UnionArraylist.addAll(liquidarArrayList);
        }
        if (!LiquidacionContadoCEListJsonString.equals("")){
            DocumentoLiquidar fromJson[] = gson.fromJson(LiquidacionContadoCEListJsonString, DocumentoLiquidar[].class);
            liquidarArrayList = new ArrayList<DocumentoLiquidar>(Arrays.asList(fromJson));
            UnionArraylist.addAll(liquidarArrayList);
        }

        ArrayList<ResumenCargoCobranza> ListResumen = new ArrayList<>();
        Double MontoTotal;
        Integer CantidadItems;
        DocumentoLiquidar tmp;
        while (UnionArraylist.size() > 0) {
            tmp = UnionArraylist.get(0);
            UnionArraylist.remove(0);
            if (tmp.getMonto() != null) {
                MontoTotal = tmp.getMonto();
            }else {MontoTotal = 0.0;}
            CantidadItems = 1;
            for (int j = 0; j < UnionArraylist.size(); j++) {
                if (tmp.getTipoLiquidacion().equals(UnionArraylist.get(j).getTipoLiquidacion())) {
                    if (UnionArraylist.get(j).getMonto() != null) {
                        MontoTotal += UnionArraylist.get(j).getMonto();
                    }
                    CantidadItems++;
                    UnionArraylist.remove(j);
                    j--;
                }
            }
            ResumenCargoCobranza RCC = new ResumenCargoCobranza(
                    tmp.getTipoLiquidacion(),
                    MontoTotal,
                    CantidadItems,
                    PKIDResponsable);
            ListResumen.add(RCC);
        }

        RvLiquidaciones.setLayoutManager(new LinearLayoutManager(this));
        AdaCargoCobranza adaCargoCobranza = new AdaCargoCobranza(ListResumen, this);
        RvLiquidaciones.setAdapter(adaCargoCobranza);
        adaCargoCobranza.notifyDataSetChanged();
    }

    class ValidarComprobantes extends AsyncTask{
        ArrayList<Validar> codigosAnalizar;
        ArrayList<DocumentoNoValido> lDocNoVal;
        ArrayList<DocumentoLiquidar> UnionArraylist = new ArrayList<>();
        String ErrorWS = "";

        @Override
        protected void onPreExecute() {
            ProgressDialog.show();
            codigosAnalizar = new ArrayList<>();
            UnionLiquidacionGuardar = new ArrayList<>();
            if (!LiquidacionEfectivoListJsonString.equals("")){
                DocumentoLiquidar fromJson[] = gson.fromJson(LiquidacionEfectivoListJsonString, DocumentoLiquidar[].class);
                liquidarArrayList = new ArrayList<DocumentoLiquidar>(Arrays.asList(fromJson));
                UnionLiquidacionGuardar.addAll(liquidarArrayList);
                for (DocumentoLiquidar documentoLiquidar : liquidarArrayList){
                    if (documentoLiquidar.getMonto() != 0){
                        if (!documentoLiquidar.getNumeroDocumento().equals("")){
                            codigosAnalizar.add(new Validar(documentoLiquidar.getDocPKID(), documentoLiquidar.getMonto()));
                        }
                        else{
                            ErrorWS = "Debe llenar el campo NÚMERO DE RECIBO en el comprobante "+ documentoLiquidar.getNumCp() +" antes de proceder.";
                            cancel(true);
                        }
                    }
                    else{
                        ErrorWS = "Debe llenar el campo MONTO en el comprobante "+ documentoLiquidar.getNumCp() +" antes de proceder.";
                        cancel(true);
                    }
                }
            }

            if (!LiquidacionDepositoListJsonString.equals("")){
                DocumentoLiquidar fromJson[] = gson.fromJson(LiquidacionDepositoListJsonString, DocumentoLiquidar[].class);
                liquidarArrayList = new ArrayList<DocumentoLiquidar>(Arrays.asList(fromJson));
                UnionLiquidacionGuardar.addAll(liquidarArrayList);
                for (DocumentoLiquidar documentoLiquidar : liquidarArrayList){
                    if (documentoLiquidar.getMonto() != 0) {
                        //if (documentoLiquidar.getNumeroMedioPago() != null) {
                        if (!documentoLiquidar.getNumeroDocumento().equals("")){
                                codigosAnalizar.add(new Validar(documentoLiquidar.getDocPKID(), documentoLiquidar.getMonto()));
                            }
                            else {
                                ErrorWS = "Debe llenar el campo NÚMERO DOCUMENTO en el comprobante "+ documentoLiquidar.getNumCp() +" antes de proceder.";
                                cancel(true);
                            }
                        /*}
                        else {
                            ErrorWS = "Debe llenar el campo NÚMERO MEDIO DE PAGO en el comprobante "+ documentoLiquidar.getNumCp() +" antes de proceder.";
                            cancel(true);
                        }*/
                    }
                    else{
                        ErrorWS = "Debe llenar el campo MONTO en el comprobante "+ documentoLiquidar.getNumCp() +" antes de proceder.";
                        cancel(true);
                    }
                }
            }

            if (!LiquidacionChequeListJsonString.equals("")){
                DocumentoLiquidar fromJson[] = gson.fromJson(LiquidacionChequeListJsonString, DocumentoLiquidar[].class);
                liquidarArrayList = new ArrayList<DocumentoLiquidar>(Arrays.asList(fromJson));
                UnionLiquidacionGuardar.addAll(liquidarArrayList);
                for (DocumentoLiquidar documentoLiquidar : liquidarArrayList){
                    if (documentoLiquidar.getMonto() != 0) {
                        //if (documentoLiquidar.getNumeroMedioPago() != null) {
                            if (!documentoLiquidar.getNumeroDocumento().equals("")){
                                codigosAnalizar.add(new Validar(documentoLiquidar.getDocPKID(), documentoLiquidar.getMonto()));
                            }
                            else {
                                ErrorWS = "Debe llenar el campo NÚMERO DOCUMENTO en el comprobante "+ documentoLiquidar.getNumCp() +" antes de proceder.";
                                cancel(true);
                            }
                        /*}
                        else {
                            ErrorWS = "Debe llenar el campo NÚMERO MEDIO DE PAGO en el comprobante "+ documentoLiquidar.getNumCp() +" antes de proceder.";
                            cancel(true);
                        }*/
                    }
                    else{
                        ErrorWS = "Debe llenar el campo MONTO en el comprobante "+ documentoLiquidar.getNumCp() +" antes de proceder.";
                        cancel(true);
                    }
                }
            }

            if (!LiquidacionChequeDiferidoListJsonString.equals("")){
                DocumentoLiquidar fromJson[] = gson.fromJson(LiquidacionChequeDiferidoListJsonString, DocumentoLiquidar[].class);
                liquidarArrayList = new ArrayList<DocumentoLiquidar>(Arrays.asList(fromJson));
                UnionLiquidacionGuardar.addAll(liquidarArrayList);
                for (DocumentoLiquidar documentoLiquidar : liquidarArrayList){
                    if (documentoLiquidar.getMonto() != 0) {
                        if (!documentoLiquidar.getNumeroMedioPago().equals("")) {
                            if (!documentoLiquidar.getNumeroDocumento().equals("")){
                                codigosAnalizar.add(new Validar(documentoLiquidar.getDocPKID(), documentoLiquidar.getMonto()));
                            }
                            else {
                                ErrorWS = "Debe llenar el campo NÚMERO DOCUMENTO en el comprobante "+ documentoLiquidar.getNumCp() +" antes de proceder.";
                                cancel(true);
                            }
                        }
                        else {
                            ErrorWS = "Debe llenar el campo NÚMERO MEDIO DE PAGO en el comprobante "+ documentoLiquidar.getNumCp() +" antes de proceder.";
                            cancel(true);
                        }
                    }
                    else{
                        ErrorWS = "Debe llenar el campo MONTO en el comprobante "+ documentoLiquidar.getNumCp() +" antes de proceder.";
                        cancel(true);
                    }
                }
            }
            if (!LiquidacionContadoCEListJsonString.equals("")){
                DocumentoLiquidar fromJson[] = gson.fromJson(LiquidacionContadoCEListJsonString, DocumentoLiquidar[].class);
                liquidarArrayList = new ArrayList<DocumentoLiquidar>(Arrays.asList(fromJson));
                UnionLiquidacionGuardar.addAll(liquidarArrayList);
                for (DocumentoLiquidar documentoLiquidar : liquidarArrayList){
                    if (documentoLiquidar.getMonto() != 0) {
                        codigosAnalizar.add(new Validar(documentoLiquidar.getDocPKID(), documentoLiquidar.getMonto()));
                    }
                    else{
                        ErrorWS = "Debe llenar el campo MONTO en el comprobante "+ documentoLiquidar.getNumCp() +" antes de proceder.";
                        cancel(true);
                    }
                }
            }
        }

        @Override
        protected Object doInBackground(Object[] objects) {
            String SOAP_ACTION = "http://sanjuancito.com/DocumentoNoValido2";
            String NAMESPACE = "http://sanjuancito.com/";
            String METHOD_NAME = "DocumentoNoValido2";
            String URL = "https://aplicaciones.comsanjuan.com/WSCobranza/Servicios.asmx?WSDL";
            //String URL = "http://inmovil.comsanjuan.com/WSCobranza/Servicios.asmx?WSDL";
            //String URL = "http://192.168.2.20/WSCobranza/Servicios.asmx?WSDL";

            try {
                SoapObject respuesta = new SoapObject(NAMESPACE, METHOD_NAME);

                respuesta.addProperty("codigosAnalizar", gson.toJson(codigosAnalizar));

                SoapSerializationEnvelope sobre = new SoapSerializationEnvelope(SoapEnvelope.VER11);
                sobre.dotNet = true;
                sobre.setOutputSoapObject(respuesta);
                HttpTransportSE transporte = new HttpTransportSE(URL, 5000);
                transporte.setReadTimeout(6000);
                transporte.call(SOAP_ACTION, sobre);

                SoapObject response = (SoapObject) sobre.getResponse();

                lDocNoVal = new ArrayList<DocumentoNoValido>();
                for (int j = 0; j < response.getPropertyCount(); j++) {
                    SoapObject soapObject = (SoapObject) response.getProperty(j);
                    DocumentoNoValido documentoNoValido = new DocumentoNoValido();
                    if (!soapObject.getPrimitivePropertyAsString("Obsercacion1").equals("VALIDO")){
                        documentoNoValido.setNumCp(soapObject.getPropertyAsString("Numcp1"));
                        documentoNoValido.setObservacion(soapObject.getPrimitivePropertyAsString("Obsercacion1"));
                        lDocNoVal.add(documentoNoValido);
                        for (DocumentoLiquidar tmp:UnionArraylist) {
                            if (tmp.getNumCp().equals(documentoNoValido.getNumCp())){
                                UnionArraylist.remove(tmp);
                                break;
                            }
                        }
                    }
                }
            }
            catch (SocketTimeoutException exc){
                ErrorWS = "Tiempo de espera agotado. Revise su conexión a internet.";
                cancel(true);
            }
            catch (IOException exc){
                ErrorWS = "Ocurrio un error al momento de capturar los datos. Intentelo nuevamente.";
                cancel(true);
            }catch (Exception ex){
                ErrorWS = ex.getMessage();
                cancel(true);
            }
            return null;
        }

        @Override
        protected void onPostExecute(Object o) {
            ProgressDialog.dismiss();
            if (lDocNoVal.size() > 0) {
                MostrarDialogoNoValidos(lDocNoVal);
            }
            else {
                new RegistrarCargoCobranza(UnionLiquidacionGuardar).execute();
            }
        }

        @Override
        protected void onCancelled(Object o) {
            ProgressDialog.dismiss();
            OpcionDialogo = 2;
            txtDialogoCabecera.setText("Error");
            txtDialogoMensaje.setText(ErrorWS);
            alertDialog.show();
        }
    }

    private void MostrarDialogoNoValidos(ArrayList<DocumentoNoValido> lDocNoValido) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater layoutInflater = getLayoutInflater();
        View view = layoutInflater.inflate(R.layout.dialogo_comprobantes_no_validos, null);
        builder.setView(view).setCancelable(false);
        final AlertDialog dialog = builder.create();
        Button Aceptar  = view.findViewById(R.id.btnNoValidosAceptar);
        RecyclerView rvNoValidos = (RecyclerView) view.findViewById(R.id.rvNoValidos);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        rvNoValidos.setLayoutManager(new LinearLayoutManager(this));
        AdaNoValidos adaNoValidos = new AdaNoValidos(lDocNoValido, this);
        rvNoValidos.setAdapter(adaNoValidos);

        Aceptar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();
                OpcionDialogo = 3;
                txtDialogoCabecera.setText("Aviso");
                txtDialogoMensaje.setText("¿Desea guardar la liquidación de cobranza sin incluir los comprobantes observados?");
                alertDialog.show();
            }
        });
        dialog.show();
    }

    class RegistrarCargoCobranza extends AsyncTask{
        String ErrorWS, MensajeWS;
        ArrayList<DocumentoLiquidar> UnionArraylist;

        public RegistrarCargoCobranza(ArrayList<DocumentoLiquidar> unionArraylist) {
            UnionArraylist = unionArraylist;
        }

        @Override
        protected void onPreExecute() {
            ProgressDialog.show();
        }

        @Override
        protected Object doInBackground(Object[] objects) {
            String SOAP_ACTION = "http://sanjuancito.com/GuardarCargoCobranza";
            String NAMESPACE = "http://sanjuancito.com/";
            String METHOD_NAME = "GuardarCargoCobranza";
            String URL = "https://aplicaciones.comsanjuan.com/WSCobranza/Servicios.asmx?WSDL";
            //String URL = "http://inmovil.comsanjuan.com/WSCobranza/Servicios.asmx?WSDL";
            //String URL = "http://192.168.2.20/WSCobranza/Servicios.asmx?WSDL";

            try {
                SoapObject respuesta = new SoapObject(NAMESPACE, METHOD_NAME);

                respuesta.addProperty("jsonCargoCobranza", gson.toJson(UnionArraylist));

                SoapSerializationEnvelope sobre = new SoapSerializationEnvelope(SoapEnvelope.VER11);
                sobre.dotNet = true;
                sobre.setOutputSoapObject(respuesta);
                HttpTransportSE transporte = new HttpTransportSE(URL, 10000);
                transporte.call(SOAP_ACTION, sobre);

                SoapPrimitive response = (SoapPrimitive) sobre.getResponse();
                if (response.toString().equals("Algo salio mal.")) {
                    ErrorWS = "No pudimos guardar el cargo de cobranza, por favor verifica que lo estes usando en el horario designado. Incentiva a tus compañeros a usar el app para que puedas usarlo siempre que quieras.";
                    cancel(true);
                }
                else {
                    MensajeWS = response.toString();
                }
            }
            catch (SocketTimeoutException exc){
                ErrorWS = "Tiempo de espera agotado. Revise su conexión a internet.";
                cancel(true);
            }
            catch (IOException exc){
                ErrorWS = "Ocurrio un error al momento de capturar los datos. Intentelo nuevamente.";
                cancel(true);
            }catch (Exception ex){
                ErrorWS = ex.getMessage();
                cancel(true);
            }
            return null;
        }

        @Override
        protected void onPostExecute(Object o) {
            ProgressDialog.dismiss();

            sharedPreferencesEfectivo.edit().clear().commit();
            sharedPreferencesDeposito.edit().clear().commit();
            sharedPreferencesCheque.edit().clear().commit();
            sharedPreferencesChequeDiferido.edit().clear().commit();
            sharedPreferencesContadoCE.edit().clear().commit();
            RefrescarRvLiquidaciones();

            OpcionDialogo = 2;
            txtDialogoCabecera.setText("Aviso");
            txtDialogoMensaje.setText(MensajeWS);
            alertDialog.show();
        }

        @Override
        protected void onCancelled(Object o) {
            ProgressDialog.dismiss();
            OpcionDialogo = 2;
            txtDialogoCabecera.setText("Error");
            txtDialogoMensaje.setText(ErrorWS);
            alertDialog.show();
        }
    }

    private void MostrarDialogoBusqueda() {
        AlertDialog.Builder builder = new AlertDialog.Builder(LiquidacionesActivity.this);
        LayoutInflater layoutInflater = getLayoutInflater();
        View view = layoutInflater.inflate(R.layout.buscar_doc_liquidar, null);
        builder.setView(view).setCancelable(false);
        final AlertDialog dialog = builder.create();
        final CalendarView calDialBuscarFecha = view.findViewById(R.id.BuscarCalFecha);
        EditText txtBuscarIngresar = view.findViewById(R.id.BuscarTxtIngresar);
        Spinner spnBuscarFiltrar = view.findViewById(R.id.BuscarSpnFiltrar);
        TextView Ayuda = view.findViewById(R.id.textView2);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        Button btnDialBuscarBuscar = view.findViewById(R.id.BuscarBtnBuscar);

        txtBuscarIngresar.setVisibility(View.GONE);
        spnBuscarFiltrar.setVisibility(View.GONE);
        Ayuda.setText("Seleccione la Fecha del cargo de cobranza");

        FechaSeleccionada = "";
        final SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy");

        calDialBuscarFecha.setOnDateChangeListener(new CalendarView.OnDateChangeListener() {
            @Override
            public void onSelectedDayChange(CalendarView view, int year, int month, int dayOfMonth) {
                int mes = month+1;
                FechaSeleccionada = dayOfMonth+"-"+mes+"-"+year;
                try {
                    Date fecha = sdf.parse(FechaSeleccionada);
                    FechaSeleccionada = sdf.format(fecha);
                } catch (ParseException e) {
                    e.printStackTrace();
                }

            }
        });

        Button btnDialBuscarCancelar = view.findViewById(R.id.BuscarBtnCancelar);
        btnDialBuscarCancelar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });

        btnDialBuscarBuscar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();
                if (FechaSeleccionada.equals("")) {
                    String fecha = sdf.format(new Date(calDialBuscarFecha.getDate()));
                    new BusquedaCargoCobranza(PKIDResponsable, fecha).execute();
                } else {
                    new BusquedaCargoCobranza(PKIDResponsable, FechaSeleccionada).execute();
                }
            }
        });

        dialog.show();
    }

    class BusquedaCargoCobranza extends AsyncTask{

        String idResponsable, fechaSeleccionada, ErrorWS;
        ArrayList<MiCargoCobranza> lMiCargoCobranza;

        public BusquedaCargoCobranza(String idResponsable, String fechaSeleccionada) {
            this.idResponsable = idResponsable;
            this.fechaSeleccionada = fechaSeleccionada;
        }

        @Override
        protected void onPreExecute() {
            ProgressDialog.show();
        }

        @Override
        protected Object doInBackground(Object[] objects) {
            String SOAP_ACTION = "http://sanjuancito.com/Cobranza_BusquedaCargoCobranza";
            String NAMESPACE = "http://sanjuancito.com/";
            String METHOD_NAME = "Cobranza_BusquedaCargoCobranza";
            String URL = "https://aplicaciones.comsanjuan.com/WSCobranza/Servicios.asmx?WSDL";
            //String URL = "http://inmovil.comsanjuan.com/WSCobranza/Servicios.asmx?WSDL";
            //String URL = "http://192.168.2.20/WSCobranza/Servicios.asmx?WSDL";

            try {
                SoapObject respuesta = new SoapObject(NAMESPACE, METHOD_NAME);

                respuesta.addProperty("fecha", fechaSeleccionada);
                respuesta.addProperty("idEmpleado", idResponsable);

                SoapSerializationEnvelope sobre = new SoapSerializationEnvelope(SoapEnvelope.VER11);
                sobre.dotNet = true;
                sobre.setOutputSoapObject(respuesta);
                HttpTransportSE transporte = new HttpTransportSE(URL, 10000);
                transporte.call(SOAP_ACTION, sobre);

                transporte.call(SOAP_ACTION, sobre);

                SoapObject response = (SoapObject) sobre.getResponse();
                if (response.getPropertyCount() > 0) {
                    lMiCargoCobranza = new ArrayList<MiCargoCobranza>();
                    for (int j = 0; j < response.getPropertyCount(); j++) {
                        SoapObject soapObject = (SoapObject) response.getProperty(j);
                        MiCargoCobranza miCargoCobranza = new MiCargoCobranza();
                        miCargoCobranza.setPKID(soapObject.getPrimitivePropertyAsString("Pkid"));
                        miCargoCobranza.setNumCp(soapObject.getPrimitivePropertyAsString("Numcp"));
                        miCargoCobranza.setTotal(Double.parseDouble(soapObject.getPrimitivePropertyAsString("Total")));
                        miCargoCobranza.setCerrado(Boolean.parseBoolean(soapObject.getPrimitivePropertyAsString("Cerrado")));
                        lMiCargoCobranza.add(miCargoCobranza);
                    }
                }
                else {
                    ErrorWS = "No se encontraron resultados.";
                    cancel(true);
                }
            }
            catch (SocketTimeoutException exc){
                ErrorWS = "Tiempo de espera agotado. Revise su conexión a internet.";
                cancel(true);
            }
            catch (IOException exc){
                ErrorWS = "Ocurrio un error al momento de capturar los datos. Intentelo nuevamente.";
                cancel(true);
            }
            catch (Exception exc){
                ErrorWS = exc.getMessage();
                cancel(true);
            }
            return null;
        }

        @Override
        protected void onPostExecute(Object o) {
            ProgressDialog.dismiss();
            //MostrarMiCargoCobranza(lMiCargoCobranza, fechaSeleccionada);
            Intent intent = new Intent(LiquidacionesActivity.this, ImprimirActivity.class);
            intent.putExtra("FechaSeleccionada", fechaSeleccionada);
            intent.putExtra("lMiCargoCobranza", lMiCargoCobranza);
            intent.putExtra("NombreVendedor", NombreResponsable);
            startActivity(intent);
        }

        @Override
        protected void onCancelled() {
            ProgressDialog.dismiss();
            OpcionDialogo = 2;
            txtDialogoCabecera.setText("Error");
            txtDialogoMensaje.setText(ErrorWS);
            alertDialog.show();
        }
    }

    @Override
    protected void onResume() {
        RefrescarRvLiquidaciones();
        super.onResume();
    }
}
