package com.comsanjuan.pagalo;

import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.AsyncTask;
import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CalendarView;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.comsanjuan.pagalo.Adaptadores.AdaClientes;
import com.comsanjuan.pagalo.Adaptadores.AdaLiquidarDocumentos;
import com.comsanjuan.pagalo.Adaptadores.AdaNoValidos;
import com.comsanjuan.pagalo.Adaptadores.AdaResultadoBusqueda;
import com.comsanjuan.pagalo.Entidades.Cliente;
import com.comsanjuan.pagalo.Entidades.DocumentoLiquidar;
import com.comsanjuan.pagalo.Entidades.DocumentoNoValido;
import com.comsanjuan.pagalo.Entidades.TipoCargoCobranza;
import com.getbase.floatingactionbutton.BuildConfig;
import com.getbase.floatingactionbutton.FloatingActionButton;
import com.getbase.floatingactionbutton.FloatingActionsMenu;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import org.ksoap2.SoapEnvelope;
import org.ksoap2.serialization.SoapObject;
import org.ksoap2.serialization.SoapSerializationEnvelope;
import org.ksoap2.transport.HttpTransportSE;

import java.io.IOException;
import java.lang.reflect.Type;
import java.net.SocketTimeoutException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    private String PKIDResponsable, TipoLiquidacion;

    private int OpcionDialogo;
    private View viewDialogo;
    private AlertDialog alertDialog, ProgressDialog;
    private ArrayList<TipoCargoCobranza> ListaTCC = new ArrayList<TipoCargoCobranza>();
    private String FechaSeleccionada = "";
    private ArrayList<String> codigosAnalizar;

    private Spinner SpnTCC;
    private RecyclerView RvLDocLiquidar;
    private FloatingActionsMenu FabMenu;
    private FloatingActionButton FabBuscar, FabGuardar;
    private TextView txtDialogoCabecera, txtDialogoMensaje, txtVersion;
    private Button btnDialogoAceptar, btnDialogoCancelar;

    private SharedPreferences sharedPreferencesEfectivo, sharedPreferencesDeposito, sharedPreferencesCheque, sharedPreferencesChequeDiferido, sharedPreferencesContadoCE;
    private String LiquidacionEfectivoListJsonString, LiquidacionDepositoListJsonString, LiquidacionChequeListJsonString, LiquidacionChequeDiferidoListJsonString, LiquidacionContadoCEListJsonString;
    private ArrayList<DocumentoLiquidar> liquidarArrayList = new ArrayList<>();
    private Gson gson = new Gson();

    private String nombreCliente = "";
    private Boolean clienteSeleccionado = false;

    private AdaLiquidarDocumentos adaLiquidarDocumentos;

    @Override
    public void onBackPressed() {
        MainActivity.super.finish();
        super.onBackPressed();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        sharedPreferencesEfectivo = getApplicationContext().getSharedPreferences("DocLiquidarEfectivoInfo", MODE_PRIVATE);
        sharedPreferencesDeposito = getApplicationContext().getSharedPreferences("DocLiquidarDepesitoInfo", MODE_PRIVATE);
        sharedPreferencesCheque = getApplicationContext().getSharedPreferences("DocLiquidarChequeInfo", MODE_PRIVATE);
        sharedPreferencesChequeDiferido = getApplicationContext().getSharedPreferences("DocLiquidarChequeDiferidoInfo", MODE_PRIVATE);
        sharedPreferencesContadoCE = getApplicationContext().getSharedPreferences("DocLiquidarContadoCEInfo", MODE_PRIVATE);

        SpnTCC = findViewById(R.id.MainSpnTCC);
        RvLDocLiquidar = findViewById(R.id.rvMainLiquidar);
        txtVersion = findViewById(R.id.txtMainVersion);
        txtVersion.setText("Versión: " + com.comsanjuan.pagalo.BuildConfig.VERSION_NAME);
        FabMenu = findViewById(R.id.MainFabMenu);
        FabBuscar = findViewById(R.id.MainFabBuscar);
        FabGuardar = findViewById(R.id.MainFabGuardar);

        Bundle bundle = getIntent().getExtras();
        PKIDResponsable = bundle.getString("PKIDResponsable");
        TipoLiquidacion = bundle.getString("TipoLiquidacion");
        if (TipoLiquidacion == null){
            TipoLiquidacion = "0";
        }

        LiquidacionEfectivoListJsonString = sharedPreferencesEfectivo.getString("Efectivo_Info", "");
        LiquidacionDepositoListJsonString = sharedPreferencesDeposito.getString("Deposito_Info", "");
        LiquidacionChequeListJsonString = sharedPreferencesCheque.getString("Cheque_Info", "");
        LiquidacionChequeDiferidoListJsonString = sharedPreferencesChequeDiferido.getString("ChequeDiferido_Info", "");
        LiquidacionContadoCEListJsonString = sharedPreferencesContadoCE.getString("ContadoCE_Info", "");

        if (TipoLiquidacion.equals("0")){
            if (LiquidacionEfectivoListJsonString.equals("")){
                ListaTCC.add(new TipoCargoCobranza("4087", "EFECTIVO", "CC001"));
            }
            if (LiquidacionDepositoListJsonString.equals("")){
                ListaTCC.add(new TipoCargoCobranza("4126", "DEPOSITO", "CC002"));
            }
            if (LiquidacionChequeListJsonString.equals("")){
                ListaTCC.add(new TipoCargoCobranza("4127", "CHEQUE", "CC003"));
            }
            if (LiquidacionChequeDiferidoListJsonString.equals("")){
                ListaTCC.add(new TipoCargoCobranza("4128", "CHEQUE DIFERIDO", "CC003"));
            }
            if (LiquidacionContadoCEListJsonString.equals("")){
                ListaTCC.add(new TipoCargoCobranza("4187", "CONTRA ENTREGA", "CC005"));
            }
        }
        else{
            ListaTCC.add(new TipoCargoCobranza("4087", "EFECTIVO", "CC001"));
            ListaTCC.add(new TipoCargoCobranza("4126", "DEPOSITO", "CC002"));
            ListaTCC.add(new TipoCargoCobranza("4127", "CHEQUE", "CC003"));
            ListaTCC.add(new TipoCargoCobranza("4128", "CHEQUE DIFERIDO", "CC003"));
            ListaTCC.add(new TipoCargoCobranza("4187", "CONTRA ENTREGA", "CC005"));
        }

        RefrescarRVLiquidar();
        CargarTipLiquidacion();

        AlertDialog.Builder builderProgressDialog = new AlertDialog.Builder(MainActivity.this);
        LayoutInflater layoutInflaterProgressDialog = getLayoutInflater();
        View viewProgressBar = layoutInflaterProgressDialog.inflate(R.layout.progresbar_circular, null);
        builderProgressDialog.setView(viewProgressBar).setCancelable(false);
        ProgressDialog = builderProgressDialog.create();

        FabBuscar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                FabMenu.collapse();
                MostrarDialogoBusqueda();
            }
        });

        FabGuardar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                GuardarCambios();
                FabMenu.collapse();
            }
        });

        SpnTCC.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position > 0){
                    FabMenu.setEnabled(true);
                }
                else FabMenu.setEnabled(false);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        AlertDialog.Builder builderDialogo = new AlertDialog.Builder(MainActivity.this);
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
                        alertDialog.dismiss();
                        break;
                    case 2:
                        alertDialog.dismiss();
                        onBackPressed();
                        break;
                }
            }
        });
    }

    private void MostrarDialogoBusqueda() {
        AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
        LayoutInflater layoutInflater = getLayoutInflater();
        View view = layoutInflater.inflate(R.layout.buscar_doc_liquidar, null);
        builder.setView(view).setCancelable(false);
        final AlertDialog dialog = builder.create();
        final CalendarView calDialBuscarFecha = view.findViewById(R.id.BuscarCalFecha);
        final EditText txtBuscarIngresar = view.findViewById(R.id.BuscarTxtIngresar);
        final Spinner spnBuscarFiltrar = view.findViewById(R.id.BuscarSpnFiltrar);
        final Spinner spnSerieDocumento = view.findViewById(R.id.BuscarSpnSerieDocumento);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        Button btnDialBuscarBuscar = view.findViewById(R.id.BuscarBtnBuscar);
        FechaSeleccionada = "";
        calDialBuscarFecha.setOnDateChangeListener(new CalendarView.OnDateChangeListener() {
            @Override
            public void onSelectedDayChange(CalendarView view, int year, int month, int dayOfMonth) {
                int mes = month+1;
                FechaSeleccionada = dayOfMonth+"-"+mes+"-"+year;
            }
        });

        btnDialBuscarBuscar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int tipoBusqueda;
                if (!txtBuscarIngresar.getText().equals("")){
                    tipoBusqueda = (Integer)spnBuscarFiltrar.getSelectedItemPosition();
                    switch (tipoBusqueda){
                        case 0:
                            break;
                        case 1:
                            dialog.dismiss();
                            new BusquedaDocLiquidar(tipoBusqueda, spnSerieDocumento.getSelectedItem().toString()+"-"+ txtBuscarIngresar.getText().toString()).execute();
                            break;
                        case 2:
                        case 3:
                        case 6:
                            dialog.dismiss();
                            new BusquedaDocLiquidar(tipoBusqueda, txtBuscarIngresar.getText().toString()).execute();
                            break;
                        case 4:
                            if (txtBuscarIngresar.getText().toString().length() > 5){
                                dialog.dismiss();
                                new BusquedaCliente(txtBuscarIngresar.getText().toString()).execute();
                            }
                            else {
                                Toast.makeText(MainActivity.this, "La palabra debe tener por lo menos 6 letras.", Toast.LENGTH_SHORT).show();
                            }
                            break;
                        case 5:
                            dialog.dismiss();
                            if (FechaSeleccionada.equals("")) {
                                SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy");
                                String fecha = sdf.format(new Date(calDialBuscarFecha.getDate()));
                                new BusquedaDocLiquidar(tipoBusqueda, fecha).execute();
                            }else {
                                new BusquedaDocLiquidar(tipoBusqueda, FechaSeleccionada).execute();
                            }
                            break;
                    }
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

        calDialBuscarFecha.setVisibility(View.GONE);
        txtBuscarIngresar.setVisibility(View.GONE);

        String[] TipBusqueda = {
                "Seleccione una opción",
                "Número de Comprobante",
                "Código del Vendedor",
                "Código del Cliente",
                "Nombre del Cliente",
                "Fecha",
                "Consolidado de Carga"};
        ArrayAdapter<String> stringArrayAdapter = new ArrayAdapter<String>(MainActivity.this, R.layout.spinner_item_tipo_liqui, TipBusqueda);
        spnBuscarFiltrar.setAdapter(stringArrayAdapter);

        String[] SerieDocumento = {
                "F001",
                "B001",
                "F003",
                "B003"};
        ArrayAdapter<String> stringArraySerieAdapter = new ArrayAdapter<String>(MainActivity.this, R.layout.spinner_item_serie_doc, SerieDocumento);
        spnSerieDocumento.setAdapter(stringArraySerieAdapter);

        spnBuscarFiltrar.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                InputMethodManager inputMethodManager = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
                switch (position) {
                    case 0:
                        calDialBuscarFecha.setVisibility(View.GONE);
                        txtBuscarIngresar.setVisibility(View.GONE);
                        spnSerieDocumento.setVisibility(View.GONE);
                        break;
                    case 1:
                        calDialBuscarFecha.setVisibility(View.GONE);
                        spnSerieDocumento.setVisibility(View.VISIBLE);
                        txtBuscarIngresar.setVisibility(View.VISIBLE);
                        txtBuscarIngresar.requestFocus();
                        inputMethodManager.showSoftInput(txtBuscarIngresar, 0);
                        txtBuscarIngresar.setInputType(InputType.TYPE_CLASS_PHONE);
                        break;
                    case 2:
                    case 3:
                    case 4:
                    case 6:
                        calDialBuscarFecha.setVisibility(View.GONE);
                        txtBuscarIngresar.setVisibility(View.VISIBLE);
                        spnSerieDocumento.setVisibility(View.GONE);
                        txtBuscarIngresar.requestFocus();
                        inputMethodManager.showSoftInput(txtBuscarIngresar, 0);
                        txtBuscarIngresar.setInputType(InputType.TYPE_NULL);
                        break;
                    case 5:
                        calDialBuscarFecha.setVisibility(View.VISIBLE);
                        txtBuscarIngresar.setVisibility(View.GONE);
                        spnSerieDocumento.setVisibility(View.GONE);
                        inputMethodManager.hideSoftInputFromWindow(txtBuscarIngresar.getWindowToken(), 0);
                        break;
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        dialog.show();
    }

    private void MostrarDialogoSeleccionarDocumentos(ArrayList<DocumentoLiquidar> lDocLiquidar){
        AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
        LayoutInflater layoutInflater = getLayoutInflater();
        View view = layoutInflater.inflate(R.layout.seleccionar_doc_liquidar, null);
        builder.setView(view).setCancelable(false);
        final AlertDialog dialog = builder.create();
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        final RecyclerView rvSeleccionar = (RecyclerView) view.findViewById(R.id.rvLSeleccionar);
        Button btnAceptar = view.findViewById(R.id.btnLSeleccionarAceptar);
        Button btnCancelar = view.findViewById(R.id.btnLSeleccionarCancelar);

        rvSeleccionar.setLayoutManager(new LinearLayoutManager(MainActivity.this));
        final AdaResultadoBusqueda adaResultadoBusqueda = new AdaResultadoBusqueda(lDocLiquidar, this);
        rvSeleccionar.setAdapter(adaResultadoBusqueda);
        btnCancelar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });

        btnAceptar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ArrayList<DocumentoLiquidar> UnionArraylist = new ArrayList<>();
                if (!LiquidacionEfectivoListJsonString.equals("")){
                    DocumentoLiquidar fromJson[] = gson.fromJson(LiquidacionEfectivoListJsonString, DocumentoLiquidar[].class);
                    UnionArraylist.addAll(new ArrayList<DocumentoLiquidar>(Arrays.asList(fromJson)));
                }
                if (!LiquidacionDepositoListJsonString.equals("")){
                    DocumentoLiquidar fromJson[] = gson.fromJson(LiquidacionDepositoListJsonString, DocumentoLiquidar[].class);
                    UnionArraylist.addAll(new ArrayList<DocumentoLiquidar>(Arrays.asList(fromJson)));
                }
                if (!LiquidacionChequeListJsonString.equals("")){
                    DocumentoLiquidar fromJson[] = gson.fromJson(LiquidacionChequeListJsonString, DocumentoLiquidar[].class);
                    UnionArraylist.addAll(new ArrayList<DocumentoLiquidar>(Arrays.asList(fromJson)));
                }
                if (!LiquidacionChequeDiferidoListJsonString.equals("")){
                    DocumentoLiquidar fromJson[] = gson.fromJson(LiquidacionChequeDiferidoListJsonString, DocumentoLiquidar[].class);
                    UnionArraylist.addAll(new ArrayList<DocumentoLiquidar>(Arrays.asList(fromJson)));
                }
                if (!LiquidacionContadoCEListJsonString.equals("")){
                    DocumentoLiquidar fromJson[] = gson.fromJson(LiquidacionContadoCEListJsonString, DocumentoLiquidar[].class);
                    UnionArraylist.addAll(new ArrayList<DocumentoLiquidar>(Arrays.asList(fromJson)));
                }

                codigosAnalizar = new ArrayList<>();
                ArrayList<DocumentoLiquidar> lDocLiq = new ArrayList<>();
                ArrayList<DocumentoLiquidar> lDocSel = new ArrayList<>();

                for (DocumentoLiquidar liquidar :  adaResultadoBusqueda.ListDocLiquidar){
                    if (liquidar.getSeleccionado()){
                        lDocLiq.add(liquidar);
                    }
                }

                if (UnionArraylist.size()>0) {

                    for (DocumentoLiquidar documentoLiquidar : lDocLiq) {
                        int f = 0;
                        for (DocumentoLiquidar documentoLiquidar1 : UnionArraylist) {
                            if (!documentoLiquidar.getDocPKID().equals(documentoLiquidar1.getDocPKID())) {
                                f++;
                            }
                        }
                        if (f==UnionArraylist.size()){
                            lDocSel.add(documentoLiquidar);
                        }
                    }
                }
                else {
                    lDocSel = lDocLiq;
                }

                if (lDocSel.size() > 0) {
                    for (DocumentoLiquidar documentoLiquidar:lDocSel){
                        codigosAnalizar.add(documentoLiquidar.getDocPKID());
                    }

                    new ValidarSeleccionados(gson.toJson(codigosAnalizar), lDocSel, dialog).execute();
                }
                else {
                    dialog.dismiss();
                }
            }
        });
        dialog.show();
    }

    private void MostrarDialogoNoValidos(ArrayList<DocumentoNoValido> lDocNoValido, final ArrayList<DocumentoLiquidar> lDocSel, final AlertDialog dialogNV) {
        AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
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
                SharedPreferences.Editor editor;
                if (liquidarArrayList.size() == 0) {
                    switch (TipoLiquidacion) {
                        case "4087":
                            LiquidacionEfectivoListJsonString = gson.toJson(lDocSel);
                            editor = sharedPreferencesEfectivo.edit();
                            editor.putString("Efectivo_Info", LiquidacionEfectivoListJsonString);
                            editor.commit();
                            break;
                        case "4126":
                            LiquidacionDepositoListJsonString = gson.toJson(lDocSel);
                            editor = sharedPreferencesDeposito.edit();
                            editor.putString("Deposito_Info", LiquidacionDepositoListJsonString);
                            editor.commit();
                            break;
                        case "4127":
                            LiquidacionChequeListJsonString = gson.toJson(lDocSel);
                            editor = sharedPreferencesCheque.edit();
                            editor.putString("Cheque_Info", LiquidacionChequeListJsonString);
                            editor.commit();
                            break;
                        case "4128":
                            LiquidacionChequeDiferidoListJsonString = gson.toJson(lDocSel);
                            editor = sharedPreferencesChequeDiferido.edit();
                            editor.putString("ChequeDiferido_Info", LiquidacionChequeDiferidoListJsonString);
                            editor.commit();
                            break;
                        case "4187":
                            LiquidacionContadoCEListJsonString = gson.toJson(lDocSel);
                            editor = sharedPreferencesContadoCE.edit();
                            editor.putString("ContadoCE_Info", LiquidacionContadoCEListJsonString);
                            editor.commit();
                            break;
                    }
                } else {
                    for (DocumentoLiquidar tmp : lDocSel) {
                        liquidarArrayList.add(tmp);
                    }
                    switch (TipoLiquidacion) {
                        case "4087":
                            LiquidacionEfectivoListJsonString = gson.toJson(liquidarArrayList);
                            editor = sharedPreferencesEfectivo.edit();
                            editor.putString("Efectivo_Info", LiquidacionEfectivoListJsonString);
                            editor.commit();
                            break;
                        case "4126":
                            LiquidacionDepositoListJsonString = gson.toJson(liquidarArrayList);
                            editor = sharedPreferencesDeposito.edit();
                            editor.putString("Deposito_Info", LiquidacionDepositoListJsonString);
                            editor.commit();
                            break;
                        case "4127":
                            LiquidacionChequeListJsonString = gson.toJson(liquidarArrayList);
                            editor = sharedPreferencesCheque.edit();
                            editor.putString("Cheque_Info", LiquidacionChequeListJsonString);
                            editor.commit();
                            break;
                        case "4128":
                            LiquidacionChequeDiferidoListJsonString = gson.toJson(liquidarArrayList);
                            editor = sharedPreferencesChequeDiferido.edit();
                            editor.putString("ChequeDiferido_Info", LiquidacionChequeDiferidoListJsonString);
                            editor.commit();
                            break;
                        case "4187":
                            LiquidacionContadoCEListJsonString = gson.toJson(liquidarArrayList);
                            editor = sharedPreferencesContadoCE.edit();
                            editor.putString("ContadoCE_Info", LiquidacionContadoCEListJsonString);
                            editor.commit();
                            break;
                    }
                }
                RefrescarRVLiquidar();
                SpnTCC.setEnabled(false);
                dialogNV.dismiss();

                dialog.dismiss();
            }
        });
        dialog.show();
    }

    private void CargarTipLiquidacion(){
        String[] TipLiquidacion = new String[]{};
        switch (ListaTCC.size()){
            case 0:
                TipLiquidacion = new String[]{
                        "Seleccione una opción"};
                break;
            case 1:
                TipLiquidacion = new String[]{
                        "Seleccione una opción",
                        ListaTCC.get(0).getCodigo()+" "+ListaTCC.get(0).getDescripcion()};
                break;
            case 2:
                TipLiquidacion = new String[]{
                        "Seleccione una opción",
                        ListaTCC.get(0).getCodigo()+" "+ListaTCC.get(0).getDescripcion(),
                        ListaTCC.get(1).getCodigo()+" "+ListaTCC.get(1).getDescripcion()};
                break;
            case 3:
                TipLiquidacion = new String[]{
                        "Seleccione una opción",
                        ListaTCC.get(0).getCodigo()+" "+ListaTCC.get(0).getDescripcion(),
                        ListaTCC.get(1).getCodigo()+" "+ListaTCC.get(1).getDescripcion(),
                        ListaTCC.get(2).getCodigo()+" "+ListaTCC.get(2).getDescripcion()};
                break;
            case 4:
                TipLiquidacion = new String[]{
                        "Seleccione una opción",
                        ListaTCC.get(0).getCodigo()+" "+ListaTCC.get(0).getDescripcion(),
                        ListaTCC.get(1).getCodigo()+" "+ListaTCC.get(1).getDescripcion(),
                        ListaTCC.get(2).getCodigo()+" "+ListaTCC.get(2).getDescripcion(),
                        ListaTCC.get(3).getCodigo()+" "+ListaTCC.get(3).getDescripcion()};
                break;
            case 5:
                TipLiquidacion = new String[]{
                        "Seleccione una opción",
                        ListaTCC.get(0).getCodigo()+" "+ListaTCC.get(0).getDescripcion(),
                        ListaTCC.get(1).getCodigo()+" "+ListaTCC.get(1).getDescripcion(),
                        ListaTCC.get(2).getCodigo()+" "+ListaTCC.get(2).getDescripcion(),
                        ListaTCC.get(3).getCodigo()+" "+ListaTCC.get(3).getDescripcion(),
                        ListaTCC.get(4).getCodigo()+" "+ListaTCC.get(4).getDescripcion()};
                break;
        }
        if (liquidarArrayList.size() > 0){
            switch (TipoLiquidacion) {
                case "4087":
                    SpnTCC.post(new Runnable() {
                        @Override
                        public void run() {
                            SpnTCC.setSelection(1);
                        }
                    });
                    SpnTCC.setEnabled(false);
                    break;
                case "4126":
                    SpnTCC.post(new Runnable() {
                        @Override
                        public void run() {
                            SpnTCC.setSelection(2);
                        }
                    });
                    SpnTCC.setEnabled(false);
                    break;
                case "4127":
                    SpnTCC.post(new Runnable() {
                        @Override
                        public void run() {
                            SpnTCC.setSelection(3);
                        }
                    });
                    SpnTCC.setEnabled(false);
                    break;
                case "4128":
                    SpnTCC.post(new Runnable() {
                        @Override
                        public void run() {
                            SpnTCC.setSelection(4);
                        }
                    });
                    SpnTCC.setEnabled(false);
                    break;
                case "4187":
                    SpnTCC.post(new Runnable() {
                        @Override
                        public void run() {
                            SpnTCC.setSelection(5);
                        }
                    });
                    SpnTCC.setEnabled(false);
                    break;
            }
        }
        ArrayAdapter<String> stringArrayAdapter = new ArrayAdapter<String>(MainActivity.this, R.layout.spinner_item_tipo_liqui, TipLiquidacion);
        SpnTCC.setAdapter(stringArrayAdapter);
    }

    class BusquedaCliente extends AsyncTask{
        String Filtro, ErrorWS;
        ArrayList<Cliente> lClientes = new ArrayList<>();

        public BusquedaCliente(String filtro) {
            Filtro = filtro;
        }

        @Override
        protected void onPreExecute() {
            ProgressDialog.show();
        }

        @Override
        protected Object doInBackground(Object[] objects) {
            String SOAP_ACTION = "http://sanjuancito.com/jsonMostrarClientes";
            String NAMESPACE = "http://sanjuancito.com/";
            String METHOD_NAME = "jsonMostrarClientes";
            String URL = "https://aplicaciones.comsanjuan.com/WSCobranza/Servicios.asmx?WSDL";

            try {
                SoapObject respuesta = new SoapObject(NAMESPACE, METHOD_NAME);
                respuesta.addProperty("filtro", Filtro);

                SoapSerializationEnvelope sobre = new SoapSerializationEnvelope(SoapEnvelope.VER11);
                sobre.dotNet = true;
                sobre.setOutputSoapObject(respuesta);
                HttpTransportSE transporte = new HttpTransportSE(URL, 5000);
                //transporte.setReadTimeout(6000);
                transporte.call(SOAP_ACTION, sobre);

                String jsonResultado = sobre.getResponse().toString();
                if (!jsonResultado.equals("null")){
                    Type type = new TypeToken<List<Cliente>>(){}.getType();
                    lClientes = gson.fromJson(jsonResultado, type);
                }

                if (lClientes.size() == 0) {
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
            }catch (Exception ex){
                ErrorWS = ex.getMessage();
                cancel(true);
            }
            return null;
        }

        @Override
        protected void onPostExecute(Object o) {
            ProgressDialog.dismiss();
            MostrarClientes(lClientes);
        }

        @Override
        protected void onCancelled() {
            ProgressDialog.dismiss();
            OpcionDialogo = 1;
            txtDialogoCabecera.setText("Error");
            txtDialogoMensaje.setText(ErrorWS);
            alertDialog.show();
        }
    }

    private void MostrarClientes(ArrayList<Cliente> clientes) {
        AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
        LayoutInflater layoutInflater = getLayoutInflater();
        View view = layoutInflater.inflate(R.layout.seleccionar_doc_liquidar, null);
        builder.setView(view).setCancelable(false);
        final AlertDialog dialog = builder.create();
        Button Aceptar  = view.findViewById(R.id.btnLSeleccionarAceptar);
        Button Cancelar  = view.findViewById(R.id.btnLSeleccionarCancelar);
        RecyclerView rvClientes = view.findViewById(R.id.rvLSeleccionar);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        rvClientes.setLayoutManager(new LinearLayoutManager(this));
        final AdaClientes adaClientes = new AdaClientes(clientes, this, Aceptar);
        rvClientes.setAdapter(adaClientes);

        Cancelar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();
            }
        });

        Aceptar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();
                new BusquedaDocLiquidar(4, adaClientes.filtro).execute();
            }
        });

        dialog.show();
    }

    class BusquedaDocLiquidar extends AsyncTask{
        int TipoBusqueda;
        String Filtro, ErrorWS;
        ArrayList<DocumentoLiquidar> lDocLiquidar;

        public BusquedaDocLiquidar(int tipoBusqueda, String filtro) {
            TipoBusqueda = tipoBusqueda;
            Filtro = filtro;
        }

        @Override
        protected void onPreExecute() {
            TipoLiquidacion = ListaTCC.get((Integer) SpnTCC.getSelectedItemPosition()-1).getPKID();
            ProgressDialog.show();
        }

        @Override
        protected Object doInBackground(Object[] objects) {
            //String SOAP_ACTION = "http://sanjuancito.com/BusquedaDocLiquidar";
            String SOAP_ACTION = "http://sanjuancito.com/BusquedaDocLiquidarBETA";
            String NAMESPACE = "http://sanjuancito.com/";
            //String METHOD_NAME = "BusquedaDocLiquidar";
            String METHOD_NAME = "BusquedaDocLiquidarBETA";
            String URL = "https://aplicaciones.comsanjuan.com/WSCobranza/Servicios.asmx?WSDL";
            //String URL = "http://inmovil.comsanjuan.com/WSCobranza/Servicios.asmx?WSDL";
            //String URL = "http://192.168.2.20/WSCobranza/Servicios.asmx?WSDL";

            try {
                SoapObject respuesta = new SoapObject(NAMESPACE, METHOD_NAME);

                respuesta.addProperty("TipoBusqueda", TipoBusqueda);
                respuesta.addProperty("Filtro", Filtro);
                respuesta.addProperty("IdVendedor", Integer.parseInt(PKIDResponsable));

                SoapSerializationEnvelope sobre = new SoapSerializationEnvelope(SoapEnvelope.VER11);
                sobre.dotNet = true;
                sobre.setOutputSoapObject(respuesta);
                HttpTransportSE transporte = new HttpTransportSE(URL, 5000);
                //transporte.setReadTimeout(6000);
                transporte.call(SOAP_ACTION, sobre);

                //SoapObject response = (SoapObject) sobre.getResponse();
                String jsonResultado = sobre.getResponse().toString();
                lDocLiquidar = new ArrayList<DocumentoLiquidar>();
                if (!jsonResultado.equals("null")) {
                    Type type = new TypeToken<List<DocumentoLiquidar>>() {
                    }.getType();
                    lDocLiquidar = gson.fromJson(jsonResultado, type);

                    if (lDocLiquidar.size() > 0){
                        for (int i = 0; i < lDocLiquidar.size(); i++) {
                            lDocLiquidar.get(i).setTipoLiquidacion(TipoLiquidacion);
                            lDocLiquidar.get(i).setResponsablePKID(PKIDResponsable);
                            if (TipoBusqueda == 6) {
                                lDocLiquidar.get(i).setSeleccionado(true);
                            }
                        }
                    }
                    else {
                        ErrorWS = "No se encontraron resultados.";
                        cancel(true);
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
            }catch (Exception ex){
                ErrorWS = ex.getMessage();
                cancel(true);
            }
            return null;
        }

        @Override
        protected void onPostExecute(Object o) {
            ProgressDialog.dismiss();
            MostrarDialogoSeleccionarDocumentos(lDocLiquidar);
        }

        @Override
        protected void onCancelled(Object o) {
            ProgressDialog.dismiss();
            OpcionDialogo = 1;
            txtDialogoCabecera.setText("Error");
            txtDialogoMensaje.setText(ErrorWS);
            alertDialog.show();
        }
    }

    class ValidarSeleccionados extends AsyncTask{
        String codigosAnalizar, ErrorWS;
        ArrayList<DocumentoLiquidar> lDocSel;
        ArrayList<DocumentoNoValido> lDocNoVal;
        AlertDialog dialog;

        public ValidarSeleccionados(String codigosAnalizar, ArrayList<DocumentoLiquidar> lDocSel, AlertDialog dialog) {
            this.codigosAnalizar = codigosAnalizar;
            this.lDocSel = lDocSel;
            this.dialog = dialog;
        }

        @Override
        protected void onPreExecute() {
            ProgressDialog.show();
            if (liquidarArrayList.size() > 0) {
                liquidarArrayList = adaLiquidarDocumentos.getListDocLiquidar();
            }
        }

        @Override
        protected Object doInBackground(Object[] objects) {
            String SOAP_ACTION = "http://sanjuancito.com/DocumentoNoValido";
            String NAMESPACE = "http://sanjuancito.com/";
            String METHOD_NAME = "DocumentoNoValido";
            String URL = "https://aplicaciones.comsanjuan.com/WSCobranza/Servicios.asmx?WSDL";
            //String URL = "http://inmovil.comsanjuan.com/WSCobranza/Servicios.asmx?WSDL";
            //String URL = "http://192.168.2.20/WSCobranza/Servicios.asmx?WSDL";

            try {
                SoapObject respuesta = new SoapObject(NAMESPACE, METHOD_NAME);

                respuesta.addProperty("codigosAnalizar", codigosAnalizar);

                SoapSerializationEnvelope sobre = new SoapSerializationEnvelope(SoapEnvelope.VER11);
                sobre.dotNet = true;
                sobre.setOutputSoapObject(respuesta);
                HttpTransportSE transporte = new HttpTransportSE(URL, 5000);
                //transporte.setReadTimeout(6000);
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
                        for (DocumentoLiquidar tmp:lDocSel) {
                            if (tmp.getNumCp().equals(documentoNoValido.getNumCp())){
                                lDocSel.remove(tmp);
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
            Boolean listaNueva = true;
            if (lDocNoVal.size() > 0) {
                MostrarDialogoNoValidos(lDocNoVal, lDocSel, dialog);
            } else {
                SharedPreferences.Editor editor;
                if (liquidarArrayList.size() == 0) {
                    listaNueva = true;
                    switch (TipoLiquidacion) {
                        case "4087":
                            LiquidacionEfectivoListJsonString = gson.toJson(lDocSel);
                            editor = sharedPreferencesEfectivo.edit();
                            editor.putString("Efectivo_Info", LiquidacionEfectivoListJsonString);
                            editor.commit();
                            break;
                        case "4126":
                            LiquidacionDepositoListJsonString = gson.toJson(lDocSel);
                            editor = sharedPreferencesDeposito.edit();
                            editor.putString("Deposito_Info", LiquidacionDepositoListJsonString);
                            editor.commit();
                            break;
                        case "4127":
                            LiquidacionChequeListJsonString = gson.toJson(lDocSel);
                            editor = sharedPreferencesCheque.edit();
                            editor.putString("Cheque_Info", LiquidacionChequeListJsonString);
                            editor.commit();
                            break;
                        case "4128":
                            LiquidacionChequeDiferidoListJsonString = gson.toJson(lDocSel);
                            editor = sharedPreferencesChequeDiferido.edit();
                            editor.putString("ChequeDiferido_Info", LiquidacionChequeDiferidoListJsonString);
                            editor.commit();
                            break;
                        case "4187":
                            LiquidacionContadoCEListJsonString = gson.toJson(lDocSel);
                            editor = sharedPreferencesContadoCE.edit();
                            editor.putString("ContadoCE_Info", LiquidacionContadoCEListJsonString);
                            editor.commit();
                            break;
                    }
                } else {
                    listaNueva = false;
                    for (DocumentoLiquidar tmp : lDocSel) {
                        liquidarArrayList.add(tmp);
                    }
                    switch (TipoLiquidacion) {
                        case "4087":
                            LiquidacionEfectivoListJsonString = gson.toJson(liquidarArrayList);
                            editor = sharedPreferencesEfectivo.edit();
                            editor.putString("Efectivo_Info", LiquidacionEfectivoListJsonString);
                            editor.commit();
                            break;
                        case "4126":
                            LiquidacionDepositoListJsonString = gson.toJson(liquidarArrayList);
                            editor = sharedPreferencesDeposito.edit();
                            editor.putString("Deposito_Info", LiquidacionDepositoListJsonString);
                            editor.commit();
                            break;
                        case "4127":
                            LiquidacionChequeListJsonString = gson.toJson(liquidarArrayList);
                            editor = sharedPreferencesCheque.edit();
                            editor.putString("Cheque_Info", LiquidacionChequeListJsonString);
                            editor.commit();
                            break;
                        case "4128":
                            LiquidacionChequeDiferidoListJsonString = gson.toJson(liquidarArrayList);
                            editor = sharedPreferencesChequeDiferido.edit();
                            editor.putString("ChequeDiferido_Info", LiquidacionChequeDiferidoListJsonString);
                            editor.commit();
                            break;
                        case "4187":
                            LiquidacionContadoCEListJsonString = gson.toJson(lDocSel);
                            editor = sharedPreferencesContadoCE.edit();
                            editor.putString("ContadoCE_Info", LiquidacionContadoCEListJsonString);
                            editor.commit();
                            break;
                    }
                }

                if (listaNueva) {
                    RefrescarRVLiquidar();
                }
                else {
                    adaLiquidarDocumentos.setListDocLiquidar(liquidarArrayList);
                    if (lDocSel.size() == 1) {
                        RvLDocLiquidar.getAdapter().notifyItemInserted(liquidarArrayList.size());
                    } else {
                        RvLDocLiquidar.getAdapter().notifyItemRangeInserted(liquidarArrayList.size() - lDocSel.size(), lDocSel.size());
                    }
                }

                RvLDocLiquidar.getLayoutManager().scrollToPosition(liquidarArrayList.size()-1);
                SpnTCC.setEnabled(false);
                dialog.dismiss();
            }
        }

        @Override
        protected void onCancelled(Object o) {
            ProgressDialog.dismiss();
            OpcionDialogo = 1;
            txtDialogoCabecera.setText("Error");
            txtDialogoMensaje.setText(ErrorWS);
            alertDialog.show();
        }
    }

    private void RefrescarRVLiquidar(){
        switch (TipoLiquidacion){
            case "4087":
                LiquidacionEfectivoListJsonString = sharedPreferencesEfectivo.getString("Efectivo_Info", "");
                if (!LiquidacionEfectivoListJsonString.equals("")){
                    DocumentoLiquidar fromJson[] = gson.fromJson(LiquidacionEfectivoListJsonString, DocumentoLiquidar[].class);
                    liquidarArrayList = new ArrayList<DocumentoLiquidar>(Arrays.asList(fromJson));
                }
                break;
            case "4126":
                LiquidacionDepositoListJsonString = sharedPreferencesDeposito.getString("Deposito_Info", "");
                if (!LiquidacionDepositoListJsonString.equals("")){
                    DocumentoLiquidar fromJson[] = gson.fromJson(LiquidacionDepositoListJsonString, DocumentoLiquidar[].class);
                    liquidarArrayList = new ArrayList<DocumentoLiquidar>(Arrays.asList(fromJson));
                }
                break;
            case "4127":
                LiquidacionChequeListJsonString = sharedPreferencesCheque.getString("Cheque_Info", "");
                if (!LiquidacionChequeListJsonString.equals("")){
                    DocumentoLiquidar fromJson[] = gson.fromJson(LiquidacionChequeListJsonString, DocumentoLiquidar[].class);
                    liquidarArrayList = new ArrayList<DocumentoLiquidar>(Arrays.asList(fromJson));
                }
                break;
            case "4128":
                LiquidacionChequeDiferidoListJsonString = sharedPreferencesChequeDiferido.getString("ChequeDiferido_Info", "");
                if (!LiquidacionChequeDiferidoListJsonString.equals("")){
                    DocumentoLiquidar fromJson[] = gson.fromJson(LiquidacionChequeDiferidoListJsonString, DocumentoLiquidar[].class);
                    liquidarArrayList = new ArrayList<DocumentoLiquidar>(Arrays.asList(fromJson));
                }
                break;
            case "4187":
                LiquidacionContadoCEListJsonString = sharedPreferencesContadoCE.getString("ContadoCE_Info", "");
                if (!LiquidacionContadoCEListJsonString.equals("")){
                    DocumentoLiquidar fromJson[] = gson.fromJson(LiquidacionContadoCEListJsonString, DocumentoLiquidar[].class);
                    liquidarArrayList = new ArrayList<DocumentoLiquidar>(Arrays.asList(fromJson));
                    for (int i = 0; i < liquidarArrayList.size(); i++){
                        liquidarArrayList.get(i).setMonto(liquidarArrayList.get(i).getSaldo());
                    }
                }
                break;
        }

        if (liquidarArrayList.size() > 0) {
            RvLDocLiquidar.setLayoutManager(new LinearLayoutManager(this));
            adaLiquidarDocumentos = new AdaLiquidarDocumentos(liquidarArrayList, this);
            RvLDocLiquidar.setAdapter(adaLiquidarDocumentos);
            adaLiquidarDocumentos.notifyDataSetChanged();
        }

        if (liquidarArrayList.size() > 0){
            FabGuardar.setEnabled(true);
        }
        else {
            FabGuardar.setEnabled(false);
        }
    }

    private void GuardarCambios() {
        int validar = 0;
        SharedPreferences.Editor editor;
        switch (TipoLiquidacion) {
            case "4087":
                validar = 0;
                for (DocumentoLiquidar documentoLiquidar : adaLiquidarDocumentos.ListDocLiquidar){
                   if (documentoLiquidar.getMonto() != 0){
                        if (!documentoLiquidar.getNumeroDocumento().equals("")){
                            validar++;
                        }
                    }
                }
                if (validar==adaLiquidarDocumentos.ListDocLiquidar.size()) {
                    LiquidacionEfectivoListJsonString = gson.toJson(adaLiquidarDocumentos.ListDocLiquidar);
                    editor = sharedPreferencesEfectivo.edit();
                    editor.putString("Efectivo_Info", LiquidacionEfectivoListJsonString);
                    editor.commit();
                    OpcionDialogo = 2;
                    txtDialogoCabecera.setText("Operación exitosa");
                    txtDialogoMensaje.setText("Los cambios se guardaron exitosamente.");
                    alertDialog.show();
                }
                else{
                    OpcionDialogo = 1;
                    txtDialogoCabecera.setText("Advertencia");
                    txtDialogoMensaje.setText("Debe llenar todos los campos NÚMERO DE RECIBO y MONTO antes de proceder.");
                    alertDialog.show();
                }
                break;
            case "4126":
                validar = 0;
                for (DocumentoLiquidar documentoLiquidar : adaLiquidarDocumentos.ListDocLiquidar){
                    if (documentoLiquidar.getMonto() != 0){
                        //if (documentoLiquidar.getNumeroMedioPago() != null) {
                            if (!documentoLiquidar.getNumeroDocumento().equals("")){
                                validar++;
                            }
                        //}
                    }
                }
                if (validar==adaLiquidarDocumentos.ListDocLiquidar.size()) {
                    LiquidacionDepositoListJsonString = gson.toJson(adaLiquidarDocumentos.ListDocLiquidar);
                    editor = sharedPreferencesDeposito.edit();
                    editor.putString("Deposito_Info", LiquidacionDepositoListJsonString);
                    editor.commit();

                    OpcionDialogo = 2;
                    txtDialogoCabecera.setText("Operación exitosa");
                    txtDialogoMensaje.setText("Los cambios se guardaron exitosamente.");
                    alertDialog.show();
                }
                else{
                    OpcionDialogo = 1;
                    txtDialogoCabecera.setText("Advertencia");
                    txtDialogoMensaje.setText("Debe llenar todos los campos NÚMERO DE RECIBO y MONTO antes de proceder.");
                    alertDialog.show();
                }
                break;
            case "4127":
                validar = 0;
                for (DocumentoLiquidar documentoLiquidar : adaLiquidarDocumentos.ListDocLiquidar){
                    if (documentoLiquidar.getMonto() != 0){
                        //if (documentoLiquidar.getNumeroMedioPago() != null) {
                            if (!documentoLiquidar.getNumeroDocumento().equals("")){
                                validar++;
                            }
                        //}
                    }
                }
                if (validar==adaLiquidarDocumentos.ListDocLiquidar.size()) {
                    LiquidacionChequeListJsonString = gson.toJson(adaLiquidarDocumentos.ListDocLiquidar);
                    editor = sharedPreferencesCheque.edit();
                    editor.putString("Cheque_Info", LiquidacionChequeListJsonString);
                    editor.commit();

                    OpcionDialogo = 2;
                    txtDialogoCabecera.setText("Operación exitosa");
                    txtDialogoMensaje.setText("Los cambios se guardaron exitosamente.");
                    alertDialog.show();
                }
                else{
                    OpcionDialogo = 1;
                    txtDialogoCabecera.setText("Advertencia");
                    txtDialogoMensaje.setText("Debe llenar todos los campos NÚMERO DE RECIBO y MONTO antes de proceder.");
                    alertDialog.show();
                }
                break;
            case "4128":
                validar = 0;
                for (DocumentoLiquidar documentoLiquidar : adaLiquidarDocumentos.ListDocLiquidar){
                    if (documentoLiquidar.getMonto() != 0){
                        //if (documentoLiquidar.getNumeroMedioPago() != null) {
                            if (!documentoLiquidar.getNumeroDocumento().equals("")){
                                validar++;
                            }
                        //}
                    }
                }
                if (validar==adaLiquidarDocumentos.ListDocLiquidar.size()) {
                    LiquidacionChequeDiferidoListJsonString = gson.toJson(adaLiquidarDocumentos.ListDocLiquidar);
                    editor = sharedPreferencesChequeDiferido.edit();
                    editor.putString("ChequeDiferido_Info", LiquidacionChequeDiferidoListJsonString);
                    editor.commit();

                    OpcionDialogo = 2;
                    txtDialogoCabecera.setText("Operación exitosa");
                    txtDialogoMensaje.setText("Los cambios se guardaron exitosamente.");
                    alertDialog.show();
                }
                else{
                    OpcionDialogo = 1;
                    txtDialogoCabecera.setText("Advertencia");
                    txtDialogoMensaje.setText("Debe llenar todos los campos NÚMERO DE RECIBO y MONTO antes de proceder");
                    alertDialog.show();
                }
                break;
            case "4187":
                validar = 0;
                for (DocumentoLiquidar documentoLiquidar : adaLiquidarDocumentos.ListDocLiquidar){
                    if (documentoLiquidar.getMonto() != null){
                            validar++;
                    }
                }
                if (validar==adaLiquidarDocumentos.ListDocLiquidar.size()) {
                    LiquidacionContadoCEListJsonString = gson.toJson(adaLiquidarDocumentos.ListDocLiquidar);
                    editor = sharedPreferencesContadoCE.edit();
                    editor.putString("ContadoCE_Info", LiquidacionContadoCEListJsonString);
                    editor.commit();
                    OpcionDialogo = 2;
                    txtDialogoCabecera.setText("Operación exitosa");
                    txtDialogoMensaje.setText("Los cambios se guardaron exitosamente.");
                    alertDialog.show();
                }
                else{
                    OpcionDialogo = 1;
                    txtDialogoCabecera.setText("Advertencia");
                    txtDialogoMensaje.setText("Debe llenar todos los campos MONTO antes de proceder.");
                    alertDialog.show();
                }
                break;
        }
    }
}
