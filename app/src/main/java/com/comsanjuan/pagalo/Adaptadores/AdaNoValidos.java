package com.comsanjuan.pagalo.Adaptadores;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.comsanjuan.pagalo.Entidades.DocumentoNoValido;
import com.comsanjuan.pagalo.R;

import java.util.ArrayList;

public class AdaNoValidos extends RecyclerView.Adapter<AdaNoValidos.ViewHolderNoValidos> {
    public ArrayList<DocumentoNoValido> ListNoValido;
    private Context context;

    public AdaNoValidos(ArrayList<DocumentoNoValido> listNoValido, Context context) {
        ListNoValido = listNoValido;
        this.context = context;
    }

    @Override
    public ViewHolderNoValidos onCreateViewHolder(ViewGroup viewGroup, int i) {
        View view = LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.item_no_validos, viewGroup, false);
        return new ViewHolderNoValidos(view);
    }

    @Override
    public void onBindViewHolder(ViewHolderNoValidos holder, int i) {
        holder.txtNumDocumento.setText(ListNoValido.get(i).getNumCp());
        holder.txtObservacion.setText(ListNoValido.get(i).getObservacion()  );

        //holder.getView().setAnimation(AnimationUtils.loadAnimation(context, R.anim.animacion_cardview));
    }

    @Override
    public int getItemCount() {
        return ListNoValido.size();
    }

    public class ViewHolderNoValidos extends RecyclerView.ViewHolder {
        private View view;
        private TextView txtNumDocumento, txtObservacion;
        public ViewHolderNoValidos(View itemView) {
            super(itemView);
            view = itemView;
            txtNumDocumento = itemView.findViewById(R.id.txtNoValidoComprobante);
            txtObservacion = itemView.findViewById(R.id.txtNoValidoObservacion);
        }

        public View getView() {
            return view;
        }
    }
}
