package com.comsanjuan.pagalo.Adaptadores;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;

import com.comsanjuan.pagalo.Entidades.Cliente;
import com.comsanjuan.pagalo.R;

import java.util.ArrayList;
import java.util.List;

public class AdaClientes extends RecyclerView.Adapter<AdaClientes.ViewHolderClientes> {
    private ArrayList<Cliente> clientes;
    private Context context;
    private Button btnAceptar;
    private Boolean seleccionado;
    private int indiceSeleccionado;
    public String filtro;

    public AdaClientes(ArrayList<Cliente> clientes, Context context, Button btnAceptar) {
        this.clientes = clientes;
        this.context = context;
        this.btnAceptar = btnAceptar;
        seleccionado = false;
        btnAceptar.setEnabled(false);
        indiceSeleccionado = -1;
        filtro = "";
    }

    @Override
    public ViewHolderClientes onCreateViewHolder(ViewGroup viewGroup, int i) {
        View view = LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.item_cliente, viewGroup, false);
        return new AdaClientes.ViewHolderClientes(view);
    }

    @Override
    public void onBindViewHolder(ViewHolderClientes holder, int position) {
        holder.txtDocumentoCliente.setText(clientes.get(holder.getAdapterPosition()).getDocIdentidad());
        holder.txtNombreCliente.setText(clientes.get(holder.getAdapterPosition()).getNombre());

        if (clientes.get(holder.getAdapterPosition()).getSeleccionado()){
            holder.contenedor.setBackgroundColor(context.getColor(R.color.verde_claro));
            holder.cbxSeleccionar.setChecked(true);
            holder.cbxSeleccionar.setEnabled(false);
        }
        else {
            holder.cbxSeleccionar.setChecked(false);
            holder.contenedor.setBackground(null);
            holder.cbxSeleccionar.setEnabled(true);
        }

        holder.cbxSeleccionar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (holder.cbxSeleccionar.isChecked()){
                    if (indiceSeleccionado == -1){
                        indiceSeleccionado = holder.getAdapterPosition();
                        clientes.get(holder.getAdapterPosition()).setSeleccionado(true);
                        btnAceptar.setEnabled(true);
                        filtro = clientes.get(holder.getAdapterPosition()).getNombre();
                    }
                    else {
                        clientes.get(indiceSeleccionado).setSeleccionado(false);
                        indiceSeleccionado = holder.getAdapterPosition();
                        clientes.get(holder.getAdapterPosition()).setSeleccionado(true);
                    }
                    notifyDataSetChanged();
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return clientes.size();
    }

    public class ViewHolderClientes extends RecyclerView.ViewHolder {
        private View view;
        private LinearLayout contenedor;
        private CheckBox cbxSeleccionar;
        private TextView txtDocumentoCliente;
        private TextView txtNombreCliente;
        public ViewHolderClientes(View itemView) {
            super(itemView);
            view = itemView;
            contenedor = itemView.findViewById(R.id.contenedorCliente);
            cbxSeleccionar = itemView.findViewById(R.id.cbxClienteSeleccionar);
            txtDocumentoCliente = itemView.findViewById(R.id.txtClienteDocumento);
            txtNombreCliente = itemView.findViewById(R.id.txtClienteNombre);
        }
    }
}
