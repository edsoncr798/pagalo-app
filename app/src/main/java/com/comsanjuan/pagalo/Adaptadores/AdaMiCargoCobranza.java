package com.comsanjuan.pagalo.Adaptadores;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.AsyncTask;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.comsanjuan.pagalo.Entidades.DetalleCargoCobranza;
import com.comsanjuan.pagalo.Entidades.MiCargoCobranza;
import com.comsanjuan.pagalo.R;
import com.comsanjuan.pagalo.TemplatePDF.CargoCobranzaPDF;

import org.ksoap2.SoapEnvelope;
import org.ksoap2.serialization.SoapObject;
import org.ksoap2.serialization.SoapSerializationEnvelope;
import org.ksoap2.transport.HttpTransportSE;

import java.io.IOException;
import java.net.SocketTimeoutException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class AdaMiCargoCobranza extends RecyclerView.Adapter<AdaMiCargoCobranza.ViewHolderImprimirCargoCobranza> {
    public ArrayList<MiCargoCobranza> lMiCargoCobranza;
    private Context context;
    private String nombreResponsable, fechaSeleccionada;
    private AlertDialog alertDialog, ProgressDialog;
    private View viewDialogo;
    private TextView txtDialogoCabecera, txtDialogoMensaje;
    Button btnDialogoAceptar, btnDialogoCancelar;

    int OpcionDialogo;

    public AdaMiCargoCobranza(ArrayList<MiCargoCobranza> lMiCargoCobranza, Context context, String nombreResponsable, String fechaSeleccionada) {
        this.lMiCargoCobranza = lMiCargoCobranza;
        this.context = context;
        this.nombreResponsable = nombreResponsable;
        this.fechaSeleccionada = fechaSeleccionada;

        AlertDialog.Builder builderDialogo = new AlertDialog.Builder(context);
        LayoutInflater layoutInflater = (LayoutInflater) context.getSystemService( Context.LAYOUT_INFLATER_SERVICE );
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
                switch (OpcionDialogo) {
                    case 1:
                        alertDialog.dismiss();
                        break;
                }
            }
        });

        AlertDialog.Builder builderProgressDialog = new AlertDialog.Builder(context);
        LayoutInflater layoutInflaterProgressDialog = (LayoutInflater) context.getSystemService( Context.LAYOUT_INFLATER_SERVICE );
        View viewProgressBar = layoutInflaterProgressDialog.inflate(R.layout.progresbar_circular, null);
        builderProgressDialog.setView(viewProgressBar);
        ProgressDialog = builderProgressDialog.create();
    }

    @Override
    public ViewHolderImprimirCargoCobranza onCreateViewHolder(ViewGroup viewGroup, int i) {
        View view = LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.item_imprimir_cargo_cobranza, viewGroup, false);
        return new ViewHolderImprimirCargoCobranza(view);
    }

    @Override
    public void onBindViewHolder(ViewHolderImprimirCargoCobranza holder, int position) {
        holder.txtCargoCobranza.setText(lMiCargoCobranza.get(holder.getAdapterPosition()).getNumCp());
        holder.txtMonto.setText(lMiCargoCobranza.get(holder.getAdapterPosition()).getTotal().toString());
        if(lMiCargoCobranza.get(holder.getAdapterPosition()).getCerrado()){
            holder.txtCerrado.setText("Liquidado");
        }else {holder.txtCerrado.setText("Pendiente");}

        holder.btnImprimir.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                new ImprimirCargoCobranza(lMiCargoCobranza.get(holder.getAdapterPosition())).execute();
            }
        });

        //holder.getView().setAnimation(AnimationUtils.loadAnimation(context, R.anim.animacion_cardview));
    }

    @Override
    public int getItemCount() {
        return lMiCargoCobranza.size();
    }

    public class ViewHolderImprimirCargoCobranza extends RecyclerView.ViewHolder {
        private View view;
        private TextView txtCargoCobranza, txtMonto, txtCerrado;
        private ImageButton btnImprimir;
        public ViewHolderImprimirCargoCobranza(View itemView) {
            super(itemView);
            view = itemView;
            txtCargoCobranza = itemView.findViewById(R.id.txtItemImprimirCargoCobranza);
            txtMonto = itemView.findViewById(R.id.txtItemImprimirMonto);
            txtCerrado = itemView.findViewById(R.id.txtItemImprimirCerrado);
            btnImprimir = itemView.findViewById(R.id.btnItemImprimir);
        }

        public View getView() {
            return view;
        }
    }

    class ImprimirCargoCobranza extends AsyncTask {
        String ErrorWS;
        ArrayList<DetalleCargoCobranza> lDetalleCargoCobranza;
        MiCargoCobranza miCargoCobranza;
        Date fechaLiqui = null, fechaEntrega = null;

        public ImprimirCargoCobranza(MiCargoCobranza miCargoCobranza) {
            this.miCargoCobranza = miCargoCobranza;
        }

        @Override
        protected void onPreExecute() {
            ProgressDialog.show();
        }

        @Override
        protected Object doInBackground(Object[] objects) {
            String SOAP_ACTION = "http://sanjuancito.com/Cobranza_ReporteCargoCobranza";
            String NAMESPACE = "http://sanjuancito.com/";
            String METHOD_NAME = "Cobranza_ReporteCargoCobranza";
            String URL = "https://aplicaciones.comsanjuan.com/WSCobranza/Servicios.asmx?WSDL";
            //String URL = "http://inmovil.comsanjuan.com/WSCobranza/Servicios.asmx?WSDL";
            //String URL = "http://192.168.2.20/WSCobranza/Servicios.asmx?WSDL";

            try {
                SimpleDateFormat format1 = new SimpleDateFormat("dd-MM-yyyy");
                SoapObject respuesta = new SoapObject(NAMESPACE, METHOD_NAME);
                respuesta.addProperty("idCargoCobranza", miCargoCobranza.getPKID());

                SoapSerializationEnvelope sobre = new SoapSerializationEnvelope(SoapEnvelope.VER11);
                sobre.dotNet = true;
                sobre.setOutputSoapObject(respuesta);
                HttpTransportSE transporte = new HttpTransportSE(URL, 10000);
                transporte.call(SOAP_ACTION, sobre);

                SoapObject response = (SoapObject) sobre.getResponse();
                if (response.getPropertyCount() > 0) {
                    lDetalleCargoCobranza = new ArrayList<DetalleCargoCobranza>();
                    for (int j = 0; j < response.getPropertyCount(); j++) {
                        SoapObject soapObject = (SoapObject) response.getProperty(j);
                        fechaLiqui = format1.parse(fechaSeleccionada);
                        fechaEntrega = format1.parse(soapObject.getPrimitivePropertyAsString("FechaEntrega"));
                        DetalleCargoCobranza detalleCargoCobranza = new DetalleCargoCobranza();
                        detalleCargoCobranza.setFechaEmision(soapObject.getPrimitivePropertyAsString("ItemCargoCpfechaEmision"));
                        detalleCargoCobranza.setFechaEntrega(soapObject.getPrimitivePropertyAsString("FechaEntrega"));
                        detalleCargoCobranza.setNumeroComprobante(soapObject.getPrimitivePropertyAsString("ItemCargoCpNumCp"));
                        detalleCargoCobranza.setNombreCliente(soapObject.getPrimitivePropertyAsString("ItemCargoCpCliente"));
                        detalleCargoCobranza.setFechaVencimiento(soapObject.getPrimitivePropertyAsString("ItemCargoFechaVencimiento"));
                        detalleCargoCobranza.setTotal(Double.parseDouble(soapObject.getPrimitivePropertyAsString("Total")));
                        detalleCargoCobranza.setSaldo(Double.parseDouble(soapObject.getPrimitivePropertyAsString("CargoSaldo")));
                        detalleCargoCobranza.setMontoCobrado(Double.parseDouble(soapObject.getPrimitivePropertyAsString("MontoCobranza")));
                        detalleCargoCobranza.setNuevoSaldo(Double.parseDouble(soapObject.getPrimitivePropertyAsString("NvoSaldo")));
                        detalleCargoCobranza.setNumeroRecibo(soapObject.getPrimitivePropertyAsString("NumeroDocumento"));
                        detalleCargoCobranza.setDias((int) ((fechaLiqui.getTime() - fechaEntrega.getTime()) / (24 * 60 * 60 * 1000)));
                        lDetalleCargoCobranza.add(detalleCargoCobranza);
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
            SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss", Locale.getDefault());
            Date date = new Date();
            String fecha = dateFormat.format(date);
            CargoCobranzaPDF cargoCobranzaPDF = new CargoCobranzaPDF(context, miCargoCobranza.getNumCp());
            cargoCobranzaPDF.openDocument();
            cargoCobranzaPDF.addMetaData("CargoCobranza", "Cobranza", "Fausto Arias");
            String TipoLiquidacion = "";
            switch (miCargoCobranza.getNumCp().substring(0,3)) {
                case "001":
                    TipoLiquidacion = "EFECTIVO";
                    break;
                case "002":
                    TipoLiquidacion = "DEPÓSITO";
                    break;
                case "003":
                    TipoLiquidacion = "CHEQUE";
                    break;
                case "005":
                    TipoLiquidacion = "CONTADO CONTRA ENTEGRA";
                    break;
            }

            cargoCobranzaPDF.addLogo();
            cargoCobranzaPDF.addTitles("Liquidación de cobranza diaria", TipoLiquidacion, fecha, nombreResponsable, fechaSeleccionada);
            String[] header = {"F. Emisión", "F. Entrega", "#Cp", "Cliente", "F. Venc", "Total", "Saldo", "Cobrado", "Días", "Nvo. Saldo", "N° Recibo"};
            cargoCobranzaPDF.createTable(header, lDetalleCargoCobranza);
            cargoCobranzaPDF.addFooter();
            cargoCobranzaPDF.closeDocument();

            cargoCobranzaPDF.appViewPDF();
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

}
