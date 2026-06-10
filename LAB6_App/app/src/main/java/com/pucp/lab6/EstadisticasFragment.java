package com.pucp.lab6;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.QueryDocumentSnapshot;

public class EstadisticasFragment extends Fragment {

    private TextView txtTotalCount;
    private TextView txtAcertadosCount;
    private TextView txtFalladosCount;
    private TextView txtPendientesCount;
    private TextView txtSuccessRate;

    private FirebaseFirestore db;
    private FirebaseAuth auth;
    private ListenerRegistration firestoreListener;

    public EstadisticasFragment() {
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_estadisticas, container, false);

        txtTotalCount = view.findViewById(R.id.txtTotalCount);
        txtAcertadosCount = view.findViewById(R.id.txtAcertadosCount);
        txtFalladosCount = view.findViewById(R.id.txtFalladosCount);
        txtPendientesCount = view.findViewById(R.id.txtPendientesCount);
        txtSuccessRate = view.findViewById(R.id.txtSuccessRate);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        return view;
    }

    @Override
    public void onStart() {
        super.onStart();
        if (auth.getCurrentUser() != null) {
            String uid = auth.getCurrentUser().getUid();

            firestoreListener = db.collection("pronosticos")
                    .whereEqualTo("userId", uid)
                    .addSnapshotListener((snapshots, error) -> {
                        if (error != null) {
                            Log.e("msg-test", "Listen failed for stats", error);
                            return;
                        }

                        int total = 0;
                        int acertados = 0;
                        int fallados = 0;
                        int pendientes = 0;

                        if (snapshots != null) {
                            for (QueryDocumentSnapshot doc : snapshots) {
                                String estado = doc.getString("estado");
                                total++;
                                if ("Acertado".equalsIgnoreCase(estado)) {
                                    acertados++;
                                } else if ("Fallado".equalsIgnoreCase(estado)) {
                                    fallados++;
                                } else {
                                    pendientes++;
                                }
                            }
                        }

                        txtTotalCount.setText(String.valueOf(total));
                        txtAcertadosCount.setText(String.valueOf(acertados));
                        txtFalladosCount.setText(String.valueOf(fallados));
                        txtPendientesCount.setText(String.valueOf(pendientes));

                        if (total > 0) {
                            int rate = (int) (((double) acertados / total) * 100);
                            txtSuccessRate.setText(rate + "%");
                        } else {
                            txtSuccessRate.setText("0%");
                        }
                    });
        }
    }

    @Override
    public void onStop() {
        super.onStop();
        if (firestoreListener != null) {
            firestoreListener.remove();
        }
    }
}
