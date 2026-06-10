package com.pucp.lab6;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.List;

public class PronosticosFragment extends Fragment {

    private RecyclerView rvPronosticos;
    private TextView txtEmpty;
    private FloatingActionButton fabAdd;
    
    private FirebaseFirestore db;
    private FirebaseAuth auth;
    private ListenerRegistration firestoreListener;
    private PronosticosAdapter adapter;
    private List<Pronostico> listPronosticos = new ArrayList<>();

    public PronosticosFragment() {
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_pronosticos, container, false);

        rvPronosticos = view.findViewById(R.id.rvPronosticos);
        txtEmpty = view.findViewById(R.id.txtEmpty);
        fabAdd = view.findViewById(R.id.fabAdd);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        rvPronosticos.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new PronosticosAdapter(listPronosticos, pronostico -> {
            Intent intent = new Intent(getActivity(), FormPronosticoActivity.class);
            intent.putExtra("pronostico", pronostico);
            startActivity(intent);
        });
        rvPronosticos.setAdapter(adapter);

        fabAdd.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), FormPronosticoActivity.class);
            startActivity(intent);
        });

        return view;
    }

    @Override
    public void onStart() {
        super.onStart();
        if (auth.getCurrentUser() != null) {
            String uid = auth.getCurrentUser().getUid();
            
            // Listen in real-time to changes in 'pronosticos' for current user
            firestoreListener = db.collection("pronosticos")
                    .whereEqualTo("userId", uid)
                    .addSnapshotListener((snapshots, error) -> {
                        if (error != null) {
                            Log.e("msg-test", "Listen failed", error);
                            return;
                        }

                        listPronosticos.clear();
                        if (snapshots != null) {
                            for (QueryDocumentSnapshot doc : snapshots) {
                                Pronostico p = doc.toObject(Pronostico.class);
                                p.setId(doc.getId());
                                listPronosticos.add(p);
                            }
                        }
                        
                        adapter.setPronosticos(listPronosticos);

                        if (listPronosticos.isEmpty()) {
                            txtEmpty.setVisibility(View.VISIBLE);
                            rvPronosticos.setVisibility(View.GONE);
                        } else {
                            txtEmpty.setVisibility(View.GONE);
                            rvPronosticos.setVisibility(View.VISIBLE);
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
