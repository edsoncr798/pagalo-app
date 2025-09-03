package com.comsanjuan.pagalo;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.AsyncTask;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import org.ksoap2.SoapEnvelope;
import org.ksoap2.serialization.SoapObject;
import org.ksoap2.serialization.SoapSerializationEnvelope;
import org.ksoap2.transport.HttpTransportSE;

import java.io.IOException;
import java.net.SocketTimeoutException;

public class LoginActivity extends AppCompatActivity {
    private AlertDialog ProgressDialog;
    
    private EditText txtUsuario, txtContraseña;
    private Button btnAceptar;
    private TextView txtVersion;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        
        txtUsuario = findViewById(R.id.txtLoginUsuario);
        txtContraseña = findViewById(R.id.txtLoginContraseña);
        btnAceptar = findViewById(R.id.btnLoginAceptar);
        txtVersion = findViewById(R.id.txtLoginVersion);
        txtVersion.setText("Versión : " + com.comsanjuan.pagalo.BuildConfig.VERSION_NAME);

        AlertDialog.Builder builderProgressDialog = new AlertDialog.Builder(LoginActivity.this);
        LayoutInflater layoutInflaterProgressDialog = getLayoutInflater();
        View viewProgressBar = layoutInflaterProgressDialog.inflate(R.layout.progresbar_circular, null);
        builderProgressDialog.setView(viewProgressBar).setCancelable(false);
        ProgressDialog = builderProgressDialog.create();

        btnAceptar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                new ValidarVendedor().execute();
            }
        });

        txtUsuario.requestFocus();
        this.getWindow().setSoftInputMode( WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);
    }

    class ValidarVendedor extends AsyncTask{
        String PKID, NombreVendedor, ErrorWS;
        @Override
        protected void onPreExecute() {
            ProgressDialog.show();
        }

        @Override
        protected Object doInBackground(Object[] objects) {
            String SOAP_ACTION = "http://sanjuancito.com/ValidarVendedor";
            String NAMESPACE = "http://sanjuancito.com/";
            String METHOD_NAME = "ValidarVendedor";
            String URL = "http://aplicaciones.comsanjuan.com:80/WSCobranza/Servicios.asmx?WSDL";
            //String URL = "http://inmovil.comsanjuan.com/WSCobranza/Servicios.asmx?WSDL";
            //String URL = "http://192.168.2.20/WSCobranza/Servicios.asmx?WSDL";

            try{
                SoapObject respuesta = new SoapObject(NAMESPACE, METHOD_NAME);

                respuesta.addProperty("CodigoVendedor", txtUsuario.getText().toString());
                respuesta.addProperty("DniVendedor", txtContraseña.getText().toString());

                SoapSerializationEnvelope sobre = new SoapSerializationEnvelope(SoapEnvelope.VER11);
                sobre.dotNet = true;
                sobre.setOutputSoapObject(respuesta);
                HttpTransportSE transporte = new HttpTransportSE(URL, 4000);
                transporte.call(SOAP_ACTION, sobre);

                SoapObject response = (SoapObject) sobre.getResponse();
                if (response.getPropertyCount() > 0) {
                    SoapObject soapObject = (SoapObject) response.getProperty(0);
                    PKID = soapObject.getPrimitivePropertyAsString("PKID1");
                    NombreVendedor = soapObject.getPrimitivePropertyAsString("Nombre1");
                }
                else {
                    ErrorWS = "Nombre de usuario o contraseña equivocado.";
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
            Intent intent = new Intent(LoginActivity.this, LiquidacionesActivity.class);
            intent.putExtra("PKIDVendedor", PKID);
            intent.putExtra("NombreVendedor", NombreVendedor);
            startActivity(intent);
            finish();
        }

        @Override
        protected void onCancelled(Object o) {
            ProgressDialog.dismiss();
            Toast.makeText(LoginActivity.this, ErrorWS, Toast.LENGTH_SHORT).show();
        }
    }
}
