package com.comsanjuan.pagalo.Adaptadores;

import static android.content.Context.MODE_PRIVATE;

import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.RecyclerView;

import com.comsanjuan.pagalo.Entidades.DocumentoLiquidar;
import com.comsanjuan.pagalo.R;
import com.google.gson.Gson;

import java.util.ArrayList;

public class AdaLiquidarDocumentos extends RecyclerView.Adapter<AdaLiquidarDocumentos.ViewHolderLiquidarDocumentos> {
    public ArrayList<DocumentoLiquidar> ListDocLiquidar;
    private Context context;
    private SharedPreferences sharedPreferencesEfectivo, sharedPreferencesDeposito, sharedPreferencesCheque, sharedPreferencesChequeDiferido, sharedPreferencesContadoCE;
    private String LiquidacionEfectivoListJsonString, LiquidacionDepositoListJsonString, LiquidacionChequeListJsonString, LiquidacionChequeDiferidoListJsonString, LiquidacionContadoCEListJsonString, TipoLiquidacion;
    private Gson gson = new Gson();
    private int OpcionDialogo, IndiceEliminar;

    private AlertDialog alertDialog;
    private View viewDialogo;
    private TextView txtDialogoCabecera, txtDialogoMensaje;
    private Button btnDialogoAceptar, btnDialogoCancelar;

    public AdaLiquidarDocumentos(ArrayList<DocumentoLiquidar> listDocLiquidar, Context context) {
        ListDocLiquidar = listDocLiquidar;
        this.context = context;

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
                        EliminarComprobante();
                        break;
                }
            }
        });
    }

    public ArrayList<DocumentoLiquidar> getListDocLiquidar() {
        return ListDocLiquidar;
    }

    public void setListDocLiquidar(ArrayList<DocumentoLiquidar> listDocLiquidar) {
        ListDocLiquidar = listDocLiquidar;
    }

    @Override
    public ViewHolderLiquidarDocumentos onCreateViewHolder(ViewGroup viewGroup, int i) {
        View view = LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.liquidacion_documentos, viewGroup, false);
        return new ViewHolderLiquidarDocumentos(view);
    }

    @Override
    public void onBindViewHolder(ViewHolderLiquidarDocumentos holder, int position) {
        holder.NombreCliente.setText(ListDocLiquidar.get(holder.getAdapterPosition()).getNombreCliente());
        holder.Numcp.setText(ListDocLiquidar.get(holder.getAdapterPosition()).getNumCp());
        holder.MontoTotal.setText(ListDocLiquidar.get(holder.getAdapterPosition()).getTotal().toString());
        holder.MontoSaldo.setText(ListDocLiquidar.get(holder.getAdapterPosition()).getSaldo().toString());
        if (ListDocLiquidar.get(holder.getAdapterPosition()).getMonto() > 0){
            holder.MontoCobrado.setText(ListDocLiquidar.get(holder.getAdapterPosition()).getMonto().toString());
        }
        else{
            holder.MontoCobrado.setText("");
        }
        holder.NumeroRecibo.setText(ListDocLiquidar.get(holder.getAdapterPosition()).getNumeroDocumento());

        switch (ListDocLiquidar.get(holder.getAdapterPosition()).getTipoLiquidacion()){
            case "4087":
            case "4187":
                holder.MedioPago.setVisibility(View.GONE);
                holder.NumeroMedioPago.setVisibility(View.GONE);
                break;
            case "4126":
            case "4127":
            case "4128":
                holder.NumeroMedioPago.setText(ListDocLiquidar.get(holder.getAdapterPosition()).getNumeroMedioPago());
                break;
        }

        holder.MontoCobrado.setOnKeyListener(new View.OnKeyListener() {
            @Override
            public boolean onKey(View v, int keyCode, KeyEvent event) {
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    if (!holder.MontoCobrado.getText().toString().equals("")) {
                        if (Double.parseDouble(holder.MontoCobrado.getText().toString()) <= ListDocLiquidar.get(holder.getAdapterPosition()).getSaldo()) {
                            ListDocLiquidar.get(holder.getAdapterPosition()).setMonto(Double.parseDouble(holder.MontoCobrado.getText().toString()));
                        }else {
                            holder.MontoCobrado.setText("");
                            Toast.makeText(context, "La cantidad ingresada no debe ser mayor al saldo.", Toast.LENGTH_SHORT).show();
                        }
                        return true;
                    }
                }
                return false;
            }
        });

        holder.NumeroMedioPago.setOnKeyListener(new View.OnKeyListener() {
            @Override
            public boolean onKey(View view, int keyCode, KeyEvent keyEvent) {
                if (!holder.NumeroMedioPago.getText().toString().equals("")) {
                    ListDocLiquidar.get(holder.getAdapterPosition()).setNumeroMedioPago(holder.NumeroMedioPago.getText().toString());
                }
                return false;
            }
        });

        holder.NumeroRecibo.setOnKeyListener(new View.OnKeyListener() {
            @Override
            public boolean onKey(View view, int keyCode, KeyEvent keyEvent) {
                try {
                    if (!holder.NumeroRecibo.getText().toString().equals("")) {
                        ListDocLiquidar.get(holder.getAdapterPosition()).setNumeroDocumento(holder.NumeroRecibo.getText().toString());
                    }
                }catch (Exception exc){
                    Log.d("Eror", exc.getMessage());
                }
                return false;
            }
        });

        holder.btnEliminar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                for (int j = 0; j < ListDocLiquidar.size(); j++){
                    if (ListDocLiquidar.get(j).getNumCp().equals(holder.Numcp.getText())){
                        IndiceEliminar = j;
                        break;
                    }
                }
                TipoLiquidacion = ListDocLiquidar.get(IndiceEliminar).getTipoLiquidacion();
                OpcionDialogo = 1;
                txtDialogoCabecera.setText("ADVERTENCIA");
                txtDialogoMensaje.setText("¿Está seguro que desea eliminar el comprobante "+ListDocLiquidar.get(IndiceEliminar).getNumCp()+" de la liquidación?. Esta acción no se podrá deshacer.");
                alertDialog.show();
            }
        });

        //holder.getView().setAnimation(AnimationUtils.loadAnimation(context, R.anim.animacion_cardview));
    }

    @Override
    public int getItemCount() {
        return ListDocLiquidar.size();
    }

    public class ViewHolderLiquidarDocumentos extends RecyclerView.ViewHolder {
        private View view;
        private TextView NombreCliente, Numcp, MontoTotal, MontoSaldo, MedioPago;
        private EditText MontoCobrado, NumeroRecibo, NumeroMedioPago;
        private ImageButton btnEliminar;
        public ViewHolderLiquidarDocumentos(View itemView) {
            super(itemView);
            view = itemView;
            NombreCliente = itemView.findViewById(R.id.txtLiquidacionNombreCliente);
            Numcp = itemView.findViewById(R.id.txtLiquidacionNumCp);
            MontoTotal = itemView.findViewById(R.id.txtLiquidacionMontoTotal);
            MontoSaldo = itemView.findViewById(R.id.txtLiquidacionMontoSaldo);
            MontoCobrado = itemView.findViewById(R.id.txtLiquidacionMontoCobranza);
            NumeroRecibo = itemView.findViewById(R.id.txtLiquidacionNumeroDocumento);
            btnEliminar = itemView.findViewById(R.id.btnLiquidacionEliminar);
            MedioPago = itemView.findViewById(R.id.NumeroMedioPago);
            NumeroMedioPago = itemView.findViewById(R.id.txtLiquidacionNumeroMedioPago);
        }
            public View getView() {
                    return view;
                }
    }

    private void EliminarComprobante(){
        ListDocLiquidar.remove(IndiceEliminar);
        GuardarCambios(TipoLiquidacion);
        alertDialog.dismiss();
        notifyItemRemoved(IndiceEliminar);
        //notifyDataSetChanged();
        Toast.makeText(context, "Se eliminó el comprobante correctamente.", Toast.LENGTH_SHORT).show();
    }

    private void GuardarCambios(String TipoLiquidacion) {
        SharedPreferences.Editor editor;
        switch (TipoLiquidacion){
            case "4087":
                sharedPreferencesEfectivo = context.getSharedPreferences("DocLiquidarEfectivoInfo", MODE_PRIVATE);
                if (ListDocLiquidar.size() == 0) {
                    sharedPreferencesEfectivo.edit().clear().commit();
                }else {
                    LiquidacionEfectivoListJsonString = gson.toJson(ListDocLiquidar);
                    editor = sharedPreferencesEfectivo.edit();
                    editor.putString("Efectivo_Info", LiquidacionEfectivoListJsonString);
                    editor.commit();
                }
                break;
            case "4126":
                sharedPreferencesDeposito = context.getSharedPreferences("DocLiquidarDepesitoInfo", MODE_PRIVATE);
                if (ListDocLiquidar.size() == 0) {
                    sharedPreferencesDeposito.edit().clear().commit();
                }else {
                    LiquidacionDepositoListJsonString = gson.toJson(ListDocLiquidar);
                    editor = sharedPreferencesDeposito.edit();
                    editor.putString("Deposito_Info", LiquidacionDepositoListJsonString);
                    editor.commit();
                }
                break;
            case "4127":
                sharedPreferencesCheque = context.getSharedPreferences("DocLiquidarChequeInfo", MODE_PRIVATE);
                if (ListDocLiquidar.size() == 0) {
                    sharedPreferencesCheque.edit().clear().commit();
                }else {
                    LiquidacionChequeListJsonString = gson.toJson(ListDocLiquidar);
                    editor = sharedPreferencesCheque.edit();
                    editor.putString("Cheque_Info", LiquidacionChequeListJsonString);
                    editor.commit();
                }
                break;
            case "4128":
                sharedPreferencesChequeDiferido = context.getSharedPreferences("DocLiquidarChequeDiferidoInfo", MODE_PRIVATE);
                if (ListDocLiquidar.size() == 0) {
                    sharedPreferencesChequeDiferido.edit().clear().commit();
                }else {
                    LiquidacionChequeDiferidoListJsonString = gson.toJson(ListDocLiquidar);
                    editor = sharedPreferencesChequeDiferido.edit();
                    editor.putString("ChequeDiferido_Info", LiquidacionChequeDiferidoListJsonString);
                    editor.commit();
                }
                break;
            case "4187":
                sharedPreferencesContadoCE = context.getSharedPreferences("DocLiquidarContadoCEInfo", MODE_PRIVATE);
                if (ListDocLiquidar.size() == 0) {
                    sharedPreferencesContadoCE.edit().clear().commit();
                }else {
                    LiquidacionContadoCEListJsonString = gson.toJson(ListDocLiquidar);
                    editor = sharedPreferencesContadoCE.edit();
                    editor.putString("ContadoCE_Info", LiquidacionContadoCEListJsonString);
                    editor.commit();
                }
                break;
        }
    }
}
