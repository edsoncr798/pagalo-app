package com.comsanjuan.pagalo.Adaptadores;

import static android.content.Context.MODE_PRIVATE;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.RecyclerView;

import com.comsanjuan.pagalo.Entidades.ResumenCargoCobranza;
import com.comsanjuan.pagalo.MainActivity;
import com.comsanjuan.pagalo.R;

import java.util.ArrayList;

public class AdaCargoCobranza extends RecyclerView.Adapter<AdaCargoCobranza.ViewHolderCargoCobranza>  {
    public ArrayList<ResumenCargoCobranza> ListResumen;
    private Context context;

    public AdaCargoCobranza(ArrayList<ResumenCargoCobranza> listResumen, Context context) {
        ListResumen = listResumen;
        this.context = context;
    }

    @Override
    public ViewHolderCargoCobranza onCreateViewHolder(ViewGroup viewGroup, int i) {
        View view = LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.item_cargo_cobranza, viewGroup, false);
        return new ViewHolderCargoCobranza(view);
    }

    @Override
    public void onBindViewHolder(ViewHolderCargoCobranza holder, int position) {
        final AlertDialog alertDialog;
        View viewDialogo;
        final TextView txtDialogoCabecera, txtDialogoMensaje;
        Button btnDialogoAceptar, btnDialogoCancelar;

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
                String TipoCargo = ListResumen.get(holder.getAdapterPosition()).getTipoCargoCobranza();
                ListResumen.remove(holder.getAdapterPosition());
                String CargoCobranza = holder.txtTipoCargoCobranza.getText().toString();
                GuardarCambios(TipoCargo);
                alertDialog.dismiss();
                notifyItemRemoved(holder.getAdapterPosition());
                Toast.makeText(context, "Se eliminó el " + CargoCobranza + " correctamente.", Toast.LENGTH_SHORT).show();
            }
        });

        switch (ListResumen.get(holder.getAdapterPosition()).getTipoCargoCobranza()){
            case "4087":
                holder.txtTipoCargoCobranza.setText("CARGO DE COBRANZA EFECTIVO");
                break;
            case "4126":
                holder.txtTipoCargoCobranza.setText("CARGO COBRANZA - DEPOSITO");
                break;
            case "4127":
                holder.txtTipoCargoCobranza.setText("CARGO COBRANZA- CHEQUE");
                break;
            case "4128":
                holder.txtTipoCargoCobranza.setText("CARGO COBRANZA- CHEQUE DIFERIDO");
                break;
            case "4187":
                holder.txtTipoCargoCobranza.setText("CARGO COBRANZA - CONTRA ENTREGA");
                break;
        }
        holder.txtMontoTotal.setText(ListResumen.get(holder.getAdapterPosition()).getMontoTotal().toString());
        holder.txtNumeroItems.setText(ListResumen.get(holder.getAdapterPosition()).getCantidadItem().toString());

        holder.txtMontoTotal.setKeyListener(null);
        holder.txtNumeroItems.setKeyListener(null);

        holder.btnEditar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(context, MainActivity.class);
                intent.putExtra("PKIDResponsable", ListResumen.get(holder.getAdapterPosition()).getResponsablePKID());
                intent.putExtra("TipoLiquidacion", ListResumen.get(holder.getAdapterPosition()).getTipoCargoCobranza());
                context.startActivity(intent);
            }
        });
        holder.btnEliminar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String CargoCobranza = holder.txtTipoCargoCobranza.getText().toString();
                txtDialogoCabecera.setText("ADVERTENCIA");
                txtDialogoMensaje.setText("¿Está seguro que desea eliminar el " + CargoCobranza + "?. Esta acción no se podrá deshacer.");
                alertDialog.show();
            }
        });

        holder.getView().setAnimation(AnimationUtils.loadAnimation(context, R.anim.animacion_cardview));
    }

    @Override
    public int getItemCount() {
        return ListResumen.size();
    }

    public class ViewHolderCargoCobranza extends RecyclerView.ViewHolder {
        private View view;
        private TextView txtTipoCargoCobranza;
        private EditText txtMontoTotal, txtNumeroItems;
        private ImageButton btnEditar, btnEliminar;
        public ViewHolderCargoCobranza(View itemView) {
            super(itemView);
            view = itemView;
            txtTipoCargoCobranza = itemView.findViewById(R.id.txtCCTipoLiquidacion);
            txtMontoTotal = itemView.findViewById(R.id.txtCCMontoTotal);
            txtNumeroItems = itemView.findViewById(R.id.txtCCNumeroItems);
            btnEditar = itemView.findViewById(R.id.btnCCEditar);
            btnEliminar = itemView.findViewById(R.id.btnCCEliminar);
        }

        public View getView() {
            return view;
        }
    }

    private void GuardarCambios(String TipoLiquidacion) {
        switch (TipoLiquidacion){
            case "4087":
                SharedPreferences sharedPreferencesEfectivo = context.getSharedPreferences("DocLiquidarEfectivoInfo", MODE_PRIVATE);
                sharedPreferencesEfectivo.edit().clear().commit();
                break;
            case "4126":
                SharedPreferences sharedPreferencesDeposito = context.getSharedPreferences("DocLiquidarDepesitoInfo", MODE_PRIVATE);
                sharedPreferencesDeposito.edit().clear().commit();
                break;
            case "4127":
                SharedPreferences sharedPreferencesCheque = context.getSharedPreferences("DocLiquidarChequeInfo", MODE_PRIVATE);
                sharedPreferencesCheque.edit().clear().commit();
                break;
            case "4128":
                SharedPreferences sharedPreferencesChequeDiferido = context.getSharedPreferences("DocLiquidarChequeDiferidoInfo", MODE_PRIVATE);
                sharedPreferencesChequeDiferido.edit().clear().commit();
                break;
            case "4187":
                SharedPreferences sharedPreferencesContadoCE = context.getSharedPreferences("DocLiquidarContadoCEInfo", MODE_PRIVATE);
                sharedPreferencesContadoCE.edit().clear().commit();
                break;
        }
    }
}
