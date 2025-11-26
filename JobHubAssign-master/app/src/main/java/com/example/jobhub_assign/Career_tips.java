package com.example.jobhub_assign;

import android.os.Bundle;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firestore.v1.FirestoreGrpc;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link Career_tips#newInstance} factory method to
 * create an instance of this fragment.
 */
public class Career_tips extends Fragment {

    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    private String mParam1;
    private String mParam2;

    private RecyclerView recyclerView;
    private VideoAdapter adapter;
    private List<Video> tipsList;
    FirebaseFirestore db;
    public Career_tips() {
        // Required empty public constructor
    }

    public static Career_tips newInstance(String param1, String param2) {
        Career_tips fragment = new Career_tips();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mParam1 = getArguments().getString(ARG_PARAM1);
            mParam2 = getArguments().getString(ARG_PARAM2);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_career_tips, container, false);

        // Initialize RecyclerView
        recyclerView = view.findViewById(R.id.videoRecyclerView);
        recyclerView.setHasFixedSize(true);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        // Create a list of videos
        tipsList = new ArrayList<>();
        db= FirebaseFirestore.getInstance();
        loadTipsFromFirestore();
        // Set the adapter for the RecyclerView
        adapter = new VideoAdapter(tipsList);

        adapter.setTipsList(tipsList);
        recyclerView.setAdapter(adapter);

        return view;
    }

    private void loadTipsFromFirestore() {
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        DocumentReference userDoc = db.collection("users").document(userId);

        userDoc.get().addOnSuccessListener(documentSnapshot -> {
            List<String> bookmarkedTips = (List<String>) documentSnapshot.get("bookmarkedTips");

            db.collection("tips").get().addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    tipsList.clear();
                    for (QueryDocumentSnapshot document : task.getResult()) {
                        boolean isBookmarked = bookmarkedTips != null && bookmarkedTips.contains(document.getId());

                        Video tips = new Video(
                                document.getString("Tips Title"),
                                document.getString("TipsURL")
                        );
                        tips.setBookmarkedTips(isBookmarked); // Default
                        tipsList.add(tips);
                        adapter.notifyDataSetChanged();
                    }

                }
            });
        }).addOnFailureListener(e -> Log.e("Firestore", "Error fetching user bookmarks", e));
    }
}
