package com.example.academicsearchengine;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private static final int MODE_TOPICS = 0;
    private static final int MODE_TOPIC_ITEMS = 1;
    private static final int MODE_SAVED = 2;

    private EditText etSearch;
    private TextView btnClear, btnSearch, tvSubtitle;
    private LinearLayout resultsContainer;
    private TextView navHome, navSearch, navSaved, navProfile;

    private int currentMode = MODE_TOPICS;
    private int selectedTopic = 0;

    private final String[] mainTopics = {
            "Research methods",
            "Digital citizenship",
            "Study notes"
    };

    private final String[] mainDescriptions = {
            "ICT & programming research workflows, debugging tests, and technical sources.",
            "Open-source licensing, data privacy, code attribution, and safe digital habits.",
            "Java arrays & loops, Android XML layouts, and Git/GitHub study notes."
    };

    private final String[] mainBadges = {
            "ICT RESEARCH",
            "DIGITAL ETHICS",
            "CODING NOTES"
    };

    // Topic 0: Research methods (ICT & Programming)
    private final String[][] topic0Items = {
            {
                    "How do you isolate and debug a bug in Java or Android?",
                    "Reproduce the error consistently, read the stack trace/log line by line, test one small fix at a time, and verify expected vs. actual output.",
                    "https://developer.android.com/studio/debug"
            },
            {
                    "Why check time complexity and edge cases in algorithms?",
                    "An algorithm that works on small inputs can slow down or fail on empty arrays, large datasets, or boundary indexes.",
                    "https://www.geeksforgeeks.org/analysis-of-algorithms/"
            },
            {
                    "How do you evaluate technical documentation & tutorials?",
                    "Prioritize official documentation, check matching SDK/language versions, and test snippets yourself before adopting them.",
                    "https://developer.mozilla.org/en-US/docs/Web"
            }
    };

    // Topic 1: Digital citizenship (ICT & Programming)
    private final String[][] topic1Items = {
            {
                    "What should you check before reusing open-source code?",
                    "Check the repository's license files (such as MIT or Apache 2.0), follow attribution rules, and respect usage conditions.",
                    "https://choosealicense.com/"
            },
            {
                    "How do you protect API keys, credentials, and user data?",
                    "Never hardcode sensitive secrets in public code, validate user inputs, and avoid exposing private data in logs or repos.",
                    "https://owasp.org/www-project-top-ten/"
            },
            {
                    "How do you learn from examples without plagiarizing?",
                    "Study how the logic works, break the problem into steps, and write/structure your own code with clear variable names.",
                    "https://docs.github.com/en/get-started/writing-on-github/getting-started-with-writing-and-formatting-on-github/basic-writing-and-formatting-syntax"
            }
    };

    // Topic 2: Study notes (ICT & Programming)
    private final String[][] topic2Items = {
            {
                    "How do you trace Java arrays and loops without off-by-one bugs?",
                    "Track index i from 0 to length - 1, check loop conditions carefully, and trace values on small test arrays.",
                    "https://docs.oracle.com/javase/tutorial/java/nutsandbolts/arrays.html"
            },
            {
                    "How do you keep Android XML layouts clean and readable?",
                    "Group elements with LinearLayout and ScrollView, use consistent padding/margins, and name view IDs clearly.",
                    "https://developer.android.com/develop/ui/views/layout/linear"
            },
            {
                    "What are good Git & GitHub habits for student projects?",
                    "Make small, focused commits, verify remote URLs before pushing, and keep project folders organized.",
                    "https://docs.github.com/en/get-started/using-git/about-git"
            }
    };

    // Saved state per [topic][item]
    private final boolean[][] savedItems = new boolean[3][3];

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bindViews();
        setupListeners();
        renderCurrentView("");
    }

    private void bindViews() {
        etSearch = findViewById(R.id.etSearch);
        btnClear = findViewById(R.id.btnClear);
        btnSearch = findViewById(R.id.btnSearch);
        tvSubtitle = findViewById(R.id.tvSubtitle);
        resultsContainer = findViewById(R.id.resultsContainer);

        navHome = findViewById(R.id.navHome);
        navSearch = findViewById(R.id.navSearch);
        navSaved = findViewById(R.id.navSaved);
        navProfile = findViewById(R.id.navProfile);
    }

    private void setupListeners() {
        btnSearch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                renderCurrentView(etSearch.getText().toString().trim());
            }
        });

        btnClear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                etSearch.setText("");
                renderCurrentView("");
            }
        });

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String text = s.toString();
                btnClear.setVisibility(text.isEmpty() ? View.GONE : View.VISIBLE);
                renderCurrentView(text.trim());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        navHome.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                currentMode = MODE_TOPICS;
                etSearch.setText("");
                setActiveNav(navHome);
                tvSubtitle.setText("ICT & Programming Resource Hub");
                renderCurrentView("");
            }
        });

        navSearch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                currentMode = MODE_TOPICS;
                setActiveNav(navSearch);
                etSearch.requestFocus();
                renderCurrentView(etSearch.getText().toString().trim());
            }
        });

        navSaved.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                currentMode = MODE_SAVED;
                setActiveNav(navSaved);
                tvSubtitle.setText("Saved ICT Answers & Source Links");
                renderCurrentView(etSearch.getText().toString().trim());
            }
        });

        navProfile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                setActiveNav(navProfile);
                Toast.makeText(MainActivity.this, "ICT Student Edition • Copy any source link", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setActiveNav(TextView active) {
        int inactive = Color.parseColor("#5D6B7E");
        int activeColor = Color.parseColor("#3B82C4");

        navHome.setTextColor(inactive);
        navSearch.setTextColor(inactive);
        navSaved.setTextColor(inactive);
        navProfile.setTextColor(inactive);
        active.setTextColor(activeColor);
    }

    private void renderCurrentView(String query) {
        resultsContainer.removeAllViews();

        if (currentMode == MODE_TOPICS) {
            renderMainTopics(query.toLowerCase());
        } else if (currentMode == MODE_TOPIC_ITEMS) {
            addBackButton("← Back to 3 Topics");
            renderTopicItems(selectedTopic, query.toLowerCase());
        } else {
            addBackButton("← Back to Topics");
            renderSavedItems(query.toLowerCase());
        }
    }

    private void renderMainTopics(String lowerQuery) {
        int shown = 0;
        for (int i = 0; i < mainTopics.length; i++) {
            boolean matches = lowerQuery.isEmpty()
                    || mainTopics[i].toLowerCase().contains(lowerQuery)
                    || mainDescriptions[i].toLowerCase().contains(lowerQuery)
                    || mainBadges[i].toLowerCase().contains(lowerQuery);

            if (matches) {
                if (shown > 0) {
                    addDivider();
                }
                addTopicRow(i);
                shown++;
            }
        }

        if (shown == 0) {
            addEmptyMessage("No matching topic found.");
        }
    }

    private void addTopicRow(final int index) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(4), dp(16), dp(4), dp(16));

        View circle = new View(this);
        circle.setBackgroundResource(R.drawable.bg_circle_blue);
        LinearLayout.LayoutParams circleParams = new LinearLayout.LayoutParams(dp(40), dp(40));
        circleParams.setMargins(0, 0, dp(14), 0);
        circle.setLayoutParams(circleParams);

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        TextView tvBadge = new TextView(this);
        tvBadge.setText(mainBadges[index]);
        tvBadge.setTextSize(10f);
        tvBadge.setTextColor(Color.parseColor("#3B82C4"));
        tvBadge.setTypeface(null, Typeface.BOLD);
        tvBadge.setBackgroundResource(R.drawable.bg_tag_pill);
        tvBadge.setPadding(dp(8), dp(2), dp(8), dp(2));
        LinearLayout.LayoutParams badgeParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        badgeParams.setMargins(0, 0, 0, dp(5));
        tvBadge.setLayoutParams(badgeParams);

        TextView tvTitle = new TextView(this);
        tvTitle.setText(mainTopics[index]);
        tvTitle.setTextSize(17f);
        tvTitle.setTextColor(Color.parseColor("#0F172A"));
        tvTitle.setTypeface(null, Typeface.BOLD);

        TextView tvDesc = new TextView(this);
        tvDesc.setText(mainDescriptions[index]);
        tvDesc.setTextSize(13f);
        tvDesc.setTextColor(Color.parseColor("#475569"));
        tvDesc.setLineSpacing(dp(2), 1f);
        tvDesc.setPadding(0, dp(3), 0, dp(4));

        TextView tvAction = new TextView(this);
        tvAction.setText("View ICT results & source links →");
        tvAction.setTextSize(11.5f);
        tvAction.setTextColor(Color.parseColor("#3B82C4"));
        tvAction.setTypeface(null, Typeface.BOLD);

        content.addView(tvBadge);
        content.addView(tvTitle);
        content.addView(tvDesc);
        content.addView(tvAction);

        row.addView(circle);
        row.addView(content);

        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectedTopic = index;
                currentMode = MODE_TOPIC_ITEMS;
                etSearch.setText("");
                tvSubtitle.setText(mainTopics[index] + " • ICT Answers");
                renderCurrentView("");
            }
        });

        resultsContainer.addView(row);
    }

    private void renderTopicItems(int topicIndex, String lowerQuery) {
        String[][] items = getItemsForTopic(topicIndex);
        int shown = 0;

        for (int i = 0; i < items.length; i++) {
            String title = items[i][0];
            String answer = items[i][1];
            String url = items[i][2];

            boolean matches = lowerQuery.isEmpty()
                    || title.toLowerCase().contains(lowerQuery)
                    || answer.toLowerCase().contains(lowerQuery)
                    || url.toLowerCase().contains(lowerQuery);

            if (matches) {
                if (shown > 0) {
                    addDivider();
                }
                addAnswerCard(topicIndex, i, title, answer, url);
                shown++;
            }
        }

        if (shown == 0) {
            addEmptyMessage("No matching ICT answers found.");
        }
    }

    private void renderSavedItems(String lowerQuery) {
        int shown = 0;

        for (int t = 0; t < 3; t++) {
            String[][] items = getItemsForTopic(t);
            for (int i = 0; i < items.length; i++) {
                if (!savedItems[t][i]) {
                    continue;
                }

                String title = items[i][0];
                String answer = items[i][1];
                String url = items[i][2];

                boolean matches = lowerQuery.isEmpty()
                        || title.toLowerCase().contains(lowerQuery)
                        || answer.toLowerCase().contains(lowerQuery)
                        || url.toLowerCase().contains(lowerQuery);

                if (matches) {
                    if (shown > 0) {
                        addDivider();
                    }
                    addAnswerCard(t, i, title, answer, url);
                    shown++;
                }
            }
        }

        if (shown == 0) {
            addEmptyMessage("No saved items yet. Tap Save on any ICT answer!");
        }
    }

    private void addAnswerCard(final int topicIndex, final int itemIndex,
                               final String title, final String answer, final String url) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(4), dp(14), dp(4), dp(14));

        TextView tvCategory = new TextView(this);
        tvCategory.setText(mainTopics[topicIndex].toUpperCase());
        tvCategory.setTextSize(10f);
        tvCategory.setTextColor(Color.parseColor("#3B82C4"));
        tvCategory.setTypeface(null, Typeface.BOLD);

        TextView tvTitle = new TextView(this);
        tvTitle.setText(title);
        tvTitle.setTextSize(15.5f);
        tvTitle.setTextColor(Color.parseColor("#0F172A"));
        tvTitle.setTypeface(null, Typeface.BOLD);
        tvTitle.setPadding(0, dp(3), 0, dp(5));

        TextView tvAnswer = new TextView(this);
        tvAnswer.setText("Answer: " + answer);
        tvAnswer.setTextSize(13f);
        tvAnswer.setTextColor(Color.parseColor("#334155"));
        tvAnswer.setLineSpacing(dp(2), 1f);

        TextView tvUrl = new TextView(this);
        tvUrl.setText("Source: " + url);
        tvUrl.setTextSize(11.5f);
        tvUrl.setTextColor(Color.parseColor("#2563EB"));
        tvUrl.setPadding(0, dp(7), 0, dp(10));

        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);

        Button btnCopy = new Button(this);
        btnCopy.setText("Copy Source Link");
        btnCopy.setAllCaps(false);
        btnCopy.setTextSize(12f);
        btnCopy.setTextColor(Color.WHITE);
        btnCopy.setBackgroundResource(R.drawable.bg_btn_primary);
        btnCopy.setPadding(dp(12), 0, dp(12), 0);
        LinearLayout.LayoutParams copyParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                dp(36)
        );
        copyParams.setMargins(0, 0, dp(8), 0);
        btnCopy.setLayoutParams(copyParams);
        btnCopy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                copyLink(title, url);
            }
        });

        final Button btnSave = new Button(this);
        boolean isAlreadySaved = savedItems[topicIndex][itemIndex];
        btnSave.setText(isAlreadySaved ? "Saved ✓" : "Save");
        btnSave.setAllCaps(false);
        btnSave.setTextSize(12f);
        btnSave.setTextColor(Color.parseColor("#1E3A5F"));
        btnSave.setBackgroundResource(R.drawable.bg_btn_secondary);
        btnSave.setPadding(dp(12), 0, dp(12), 0);
        btnSave.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                dp(36)
        ));
        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                savedItems[topicIndex][itemIndex] = !savedItems[topicIndex][itemIndex];
                boolean nowSaved = savedItems[topicIndex][itemIndex];
                btnSave.setText(nowSaved ? "Saved ✓" : "Save");
                Toast.makeText(
                        MainActivity.this,
                        nowSaved ? "Saved to SAVED tab" : "Removed from SAVED",
                        Toast.LENGTH_SHORT
                ).show();
                if (currentMode == MODE_SAVED) {
                    renderCurrentView(etSearch.getText().toString().trim());
                }
            }
        });

        actions.addView(btnCopy);
        actions.addView(btnSave);

        card.addView(tvCategory);
        card.addView(tvTitle);
        card.addView(tvAnswer);
        card.addView(tvUrl);
        card.addView(actions);

        resultsContainer.addView(card);
    }

    private void addBackButton(String label) {
        Button btnBack = new Button(this);
        btnBack.setText(label);
        btnBack.setAllCaps(false);
        btnBack.setTextSize(12.5f);
        btnBack.setTextColor(Color.parseColor("#1E3A5F"));
        btnBack.setBackgroundResource(R.drawable.bg_btn_secondary);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(38)
        );
        params.setMargins(0, dp(4), 0, dp(10));
        btnBack.setLayoutParams(params);
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                currentMode = MODE_TOPICS;
                etSearch.setText("");
                tvSubtitle.setText("ICT & Programming Resource Hub");
                renderCurrentView("");
            }
        });
        resultsContainer.addView(btnBack);
    }

    private void addDivider() {
        View divider = new View(this);
        divider.setBackgroundColor(Color.parseColor("#E2E8F0"));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(1)
        );
        divider.setLayoutParams(params);
        resultsContainer.addView(divider);
    }

    private void addEmptyMessage(String message) {
        TextView tvEmpty = new TextView(this);
        tvEmpty.setText(message);
        tvEmpty.setTextSize(13.5f);
        tvEmpty.setTextColor(Color.parseColor("#64748B"));
        tvEmpty.setGravity(Gravity.CENTER);
        tvEmpty.setPadding(dp(16), dp(44), dp(16), dp(44));
        resultsContainer.addView(tvEmpty);
    }

    private void copyLink(String label, String url) {
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (clipboard != null) {
            ClipData clip = ClipData.newPlainText(label, url);
            clipboard.setPrimaryClip(clip);
            Toast.makeText(this, "Copied: " + url, Toast.LENGTH_SHORT).show();
        }
    }

    private String[][] getItemsForTopic(int topicIndex) {
        if (topicIndex == 0) {
            return topic0Items;
        } else if (topicIndex == 1) {
            return topic1Items;
        } else {
            return topic2Items;
        }
    }

    private int dp(int value) {
        float density = getResources().getDisplayMetrics().density;
        return Math.round(value * density);
    }
}
