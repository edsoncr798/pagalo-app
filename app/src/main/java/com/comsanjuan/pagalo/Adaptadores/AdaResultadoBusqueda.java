package com.comsanjuan.pagalo.Adaptadores;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.comsanjuan.pagalo.Entidades.DocumentoLiquidar;
import com.comsanjuan.pagalo.R;

import java.util.ArrayList;

public class AdaResultadoBusqueda extends RecyclerView.Adapter<AdaResultadoBusqueda.ViewHolderResultadoBusqueda> {
    public ArrayList<DocumentoLiquidar> ListDocLiquidar;
    private Context context;

    public AdaResultadoBusqueda(ArrayList<DocumentoLiquidar> listDocLiquidar, Context context) {
        ListDocLiquidar = listDocLiquidar;
        this.context = context;
        setHasStableIds(true);
    }

    @Override
    public ViewHolderResultadoBusqueda onCreateViewHolder(ViewGroup viewGroup, int i) {
        View view = LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.item_seleccionar_doc_liquidar, viewGroup, false);
        return new ViewHolderResultadoBusqueda(view);
    }

    @Override
    public void onBindViewHolder(ViewHolderResultadoBusqueda holder, int position) {
        holder.txtNombreCliente.setText(ListDocLiquidar.get(holder.getAdapterPosition()).getNombreCliente());
        holder.txtNumcp.setText(ListDocLiquidar.get(holder.getAdapterPosition()).getNumCp());
        holder.txtTotal.setText(ListDocLiquidar.get(holder.getAdapterPosition()).getTotal().toString());
        holder.txtSaldo.setText(ListDocLiquidar.get(holder.getAdapterPosition()).getSaldo().toString());
        holder.txtFechaDoc.setText(ListDocLiquidar.get(holder.getAdapterPosition()).getFecha());
        holder.txtFechaVencimiento.setText(ListDocLiquidar.get(holder.getAdapterPosition()).getFechaVencimiento());
        holder.txtDias.setText(ListDocLiquidar.get(holder.getAdapterPosition()).getDias());
        holder.cbxSeleccionar.setOnCheckedChangeListener(null);
        holder.cbxSeleccionar.setChecked(ListDocLiquidar.get(holder.getAdapterPosition()).getSeleccionado());

        holder.cbxSeleccionar.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                ListDocLiquidar.get(holder.getAdapterPosition()).setSeleccionado(isChecked);
                notifyItemChanged(holder.getAdapterPosition());
            }
        });

        //holder.getView().setAnimation(AnimationUtils.loadAnimation(context, R.anim.animacion_cardview));
    }

    @Override
    public int getItemCount() {
        return ListDocLiquidar.size();
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    public class ViewHolderResultadoBusqueda extends RecyclerView.ViewHolder {
        private View view;
        private TextView txtNombreCliente, txtNumcp, txtTotal, txtSaldo, txtFechaDoc, txtFechaVencimiento, txtDias;
        private CheckBox cbxSeleccionar;

        public ViewHolderResultadoBusqueda(View itemView) {
            super(itemView);
            view = itemView;
            txtNombreCliente = itemView.findViewById(R.id.txtSeleccionarNombreCliente);
            txtNumcp = itemView.findViewById(R.id.txtSeleccionarNumCp);
            txtTotal = itemView.findViewById(R.id.txtSeleccionarLiqMontoTotal);
            txtSaldo = itemView.findViewById(R.id.txtSeleccionarLiqMontoSaldo);
            txtFechaDoc = itemView.findViewById(R.id.txtSeleccionarFechaDoc);
            txtFechaVencimiento = itemView.findViewById(R.id.txtSeleccionarFechaVenc);
            txtDias = itemView.findViewById(R.id.txtSeleccionarDias);
            cbxSeleccionar = itemView.findViewById(R.id.cbxSeleccionar);
        }

        public View getView() {
            return view;
        }
    }
}
