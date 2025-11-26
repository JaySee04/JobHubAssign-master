package com.example.jobhub_assign;

import android.content.Context;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.button.MaterialButton;

import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.ArrayList;
import java.util.Locale;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link forum#newInstance} factory method to
 * create an instance of this fragment.
 */
public class forum extends Fragment {

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    List<Post> postList = new ArrayList<Post>();
    private RecyclerView recyclerView;
    private RecyclerView.Adapter adapter;
    private RecyclerView.LayoutManager layoutManager;
    private FirebaseFirestore db = FirebaseFirestore.getInstance();
    private FirebaseAuth mAuth = FirebaseAuth.getInstance(); // Add FirebaseAuth instance
    private FloatingActionButton FABAddPostForum;

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment create_post.
     */
    // TODO: Rename and change types and number of parameters
    public static create_post newInstance(String param1, String param2) {
        create_post fragment = new create_post();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        fragment.setArguments(args);
        return fragment;
    }

    public forum() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_forum, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        Spinner spinnerSortOptions = view.findViewById(R.id.spinnerSortOptions);
        recyclerView = view.findViewById(R.id.RVForumPost);
        recyclerView.setLayoutManager(new LinearLayoutManager(view.getContext()));

        adapter = new PostViewAdapter(postList, view.getContext(), this::handleLikeClick);
        recyclerView.setAdapter(adapter);


        // Load posts from Firestore
        //loadPosts();

        // Set up sorting options
        spinnerSortOptions.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String sortOption = parent.getItemAtPosition(position).toString();
                Log.d("Sorting", "Selected sort option: " + sortOption);
                loadPosts(sortOption); // Pass sort option to loadPosts
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // Default to "Newest" if nothing is selected
                loadPosts("Newest");
            }
        });

        FABAddPostForum = view.findViewById(R.id.FABAddPostForum);
        FABAddPostForum.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View v) {
                Navigation.findNavController(v).navigate(R.id.action_DestForum_to_create_post);
            }
        });
    }

    // Modify the loadPosts method in your forum class
    private void loadPosts(String sortOption) {
        CollectionReference forumRef = db.collection("forum");
        Query forumQuery;

        // Define query based on sort option
        switch (sortOption) {
            case "Newest":
                forumQuery = forumRef.orderBy("postDate", Query.Direction.DESCENDING);
                break;
            case "Oldest":
                forumQuery = forumRef.orderBy("postDate", Query.Direction.ASCENDING);
                break;
            case "Most Likes":
                forumQuery = forumRef.orderBy("likes", Query.Direction.DESCENDING);
                break;
            case "Most Comments":
                forumQuery = forumRef.orderBy("commentsCount", Query.Direction.DESCENDING);
                break;
            default:
                forumQuery = forumRef.orderBy("postDate", Query.Direction.DESCENDING);
                break;
        }

        forumQuery.get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                List<Post> newPosts = new ArrayList<>();
                List<Task<DocumentSnapshot>> userTasks = new ArrayList<>();

                for (QueryDocumentSnapshot forumDoc : task.getResult()) {
                    String postId = forumDoc.getId();
                    String postTitle = forumDoc.getString("forumTitle") != null ? forumDoc.getString("forumTitle") : "No Title";
                    String postContent = forumDoc.getString("forumContent") != null ? forumDoc.getString("forumContent") : "No Content";
                    String userId = forumDoc.getString("userId");
                    int likes = forumDoc.getLong("likes") != null ? forumDoc.getLong("likes").intValue() : 0;
                    int commentsCount = forumDoc.getLong("commentsCount") != null ? forumDoc.getLong("commentsCount").intValue() : 0;

                    Timestamp postDateTimestamp = forumDoc.getTimestamp("postDate");
                    Date postDate = postDateTimestamp != null ? postDateTimestamp.toDate() : new Date();

                    // Create task for fetching user data
                    Task<DocumentSnapshot> userTask = db.collection("users").document(userId).get();
                    userTasks.add(userTask);

                    // Store all the data needed for post creation
                    final int index = newPosts.size();
                    userTask.addOnSuccessListener(userDoc -> {
                        String postUser = userDoc.exists() && userDoc.getString("userName") != null
                                ? userDoc.getString("userName") : "Unknown User";

                        Post post = new Post(postId, postTitle, postContent, postUser, postDate, likes, commentsCount);
                        newPosts.add(post);
                    });
                }

                // Wait for all user data to be fetched
                Tasks.whenAllComplete(userTasks)
                        .addOnSuccessListener(tasks -> {
                            // Sort the posts again in memory if needed
                            switch (sortOption) {
                                case "Newest":
                                    Collections.sort(newPosts, (p1, p2) -> p2.getPostDate().compareTo(p1.getPostDate()));
                                    break;
                                case "Oldest":
                                    Collections.sort(newPosts, (p1, p2) -> p1.getPostDate().compareTo(p2.getPostDate()));
                                    break;
                                case "Most Likes":
                                    Collections.sort(newPosts, (p1, p2) -> Integer.compare(p2.getLikes(), p1.getLikes()));
                                    break;
                                case "Most Comments":
                                    Collections.sort(newPosts, (p1, p2) -> Integer.compare(p2.getCommentsCount(), p1.getCommentsCount()));
                                    break;
                            }

                            postList.clear();
                            postList.addAll(newPosts);
                            adapter.notifyDataSetChanged();
                        });
            } else {
                Log.e("Firestore", "Error fetching forum documents: ", task.getException());
            }
        });
    }

    private void handleLikeClick(String postId, View view) {
        String userId = mAuth.getCurrentUser().getUid(); // Get the authenticated user's ID

        db.collection("forum")
                .document(postId)
                .collection("reactions")
                .document(userId)
                .set(Collections.singletonMap("liked", true))
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(view.getContext(), "Liked!", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(view.getContext(), "Failed to like post", Toast.LENGTH_SHORT).show();
                });
    }
}