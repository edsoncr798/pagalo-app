package com.comsanjuan.pagalo;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.comsanjuan.pagalo.Adaptadores.AdaMiCargoCobranza;
import com.comsanjuan.pagalo.Entidades.MiCargoCobranza;

import java.util.ArrayList;

public class ImprimirActivity extends AppCompatActivity {
private TextView txtTitulo, txtVersion;
private RecyclerView rvImprimir;
private Button btnVolver;
private Boolean tienePermisoEscritura = false, tienePermisoLectura = false;
private String fechaSeleccionada, nombreResponsable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_imprimir);

        txtTitulo = findViewById(R.id.txtImprimirCargoCobranzaTitulo);
        rvImprimir = findViewById(R.id.rvImprimirCargoCobranza);
        btnVolver = findViewById(R.id.btnImprimirVolver);
        txtVersion = findViewById(R.id.txtImprimirVersion);
        txtVersion.setText("Versión : " + BuildConfig.VERSION_NAME);

        Bundle bundle = getIntent().getExtras();
        fechaSeleccionada = bundle.getString("FechaSeleccionada");
        txtTitulo.setText("Cargos de cobranza del día " + fechaSeleccionada);
        ArrayList<MiCargoCobranza> lMiCargoCobranza = (ArrayList<MiCargoCobranza>) getIntent().getSerializableExtra("lMiCargoCobranza");
        nombreResponsable = bundle.getString("NombreVendedor");

        rvImprimir.setLayoutManager(new LinearLayoutManager(this));
        AdaMiCargoCobranza adaMiCargoCobranza = new AdaMiCargoCobranza(lMiCargoCobranza, ImprimirActivity.this, nombreResponsable, fechaSeleccionada);
        rvImprimir.setAdapter(adaMiCargoCobranza);
        adaMiCargoCobranza.notifyDataSetChanged();

        ObtenerPermisoEscritura();
        ObtenerPermisoLectura();

        btnVolver.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });
    }

    private void ObtenerPermisoEscritura() {
        if (!tienePermisoEscritura) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{android.Manifest.permission.WRITE_EXTERNAL_STORAGE}, 225);
            }
            else tienePermisoEscritura = true;
        }
    }

    private void ObtenerPermisoLectura(){
        if (!tienePermisoLectura) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{android.Manifest.permission.READ_EXTERNAL_STORAGE}, 225);
            }
            else tienePermisoLectura = true;
        }
    }
}
