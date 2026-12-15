# AI Prompt Log

One entry for every AI interaction that contributed to what you submit.
If you used no AI in a lab, write "No AI used." under that lab's heading.

Copy this block for each entry:

```
### YYYY-MM-DD — <tool>
**Goal:** what you wanted
**Prompt:**
> your prompt, verbatim
**Kept / changed / rejected, and why:**
```

---

## Lab 1

### 2026-11-05 — Claude — Urbee

**Goal:** Turn our handwritten stakeholder-session notes into the decision-log table and map each decision to our open questions.

**Prompt:**
> these are the answers we got from proff from the stakeholders session, [our notes]

Follow-up prompts in the same session, while Jan was still in the room:
> 1. before arrival 2. its 14 days before the guests arrival date […] 16. from the check out 17. same like before 2 or 3 years
>
> 1. 1s 2. last stay 3. yes
>
> rearrange the numbers according to our open question file like q1, answer, q2 ans, q3 ans, ........then at last put the other teams question answers

**Kept / changed / rejected, and why:** Kept the table after checking every row against our notes. Claude pointed out unclear decisions (cancellation deadline, room changes, data retention, search time); we asked Jan about them in the session and added his answers.

### 2026-11-10 — Claude — Urbee

**Goal:** Plan the Lab 1 report and draft requirements.md (functional and non-functional requirements, traceability matrix) and the reference app analysis.

**Prompt:**
> lets do the lab report now
>
> The way you have answered looks really complicated to me. Can you tell me and explain me everything in step by step? […]
>
> now can u do the lab report

**Kept / changed / rejected, and why:** Kept the structure and the requirements after checking each one against our use cases and the decision log. Kept the open points instead of inventing targets where Jan gave no number. Claude also drafted the comparison in reference-app-lab1.md and located the evidence in the reference app's source code; Urbee checked each claim later against the running app (see 11.11).

### 2026-11-11 — Claude — Urbee

**Goal:** Update our use cases with the stakeholder decisions and align requirements.md with them.

**Prompt:**
> [pasted our use-cases.md, PROMPTS.md and a screenshot of our use case diagram]

**Kept / changed / rejected, and why:** Kept the updated flows after checking them against the decision log. Replaced UC-03 "Accept or decline a booking request" with "Change a booking", because D-06 removed owner approval.

### 2026-11-11 — Claude — Urbee

**Goal:** Understand how the report was built, so that I can explain it and do it myself in the next labs.

**Prompt:**
> Can you just make me understand and help me to understand what actually happened in the lab report and from where we are making the lab report? I just need to know how you did it so that I can understand. […]
>
> do you think will it be easy for me to understand the lab before the lab session […]? Can I explain it to the professor?

**Kept / changed / rejected, and why:** Used Claude's explanation (emails → open questions → Jan's decisions → use cases → requirements with acceptance criteria → traceability → reference app check) to understand the method. Nothing from this went into the files directly.

### 2026-11-11 — Claude — Urbee

**Goal:** Run the reference app and collect screenshots as evidence for the analysis.

**Prompt:**
> could you please guide me for running the app and add the screenshots, because I want to add this […]

**Kept / changed / rejected, and why:** Set up Java 21 and ran the app myself in IntelliJ and took all six screenshots myself. In this session Claude only wrote the picture captions in reference-app-lab1.md, which I checked against what I saw in the app. The comparison text itself had been drafted by Claude on 10.11 (see that entry).

### 2026-11-11 — Claude — Urbee

**Goal:** Remove the obsolete use case from our use case diagram.

**Prompt:**
> How can I fix the image and from where I will get the correct image if I want to update the image actually?

**Kept / changed / rejected, and why:** Claude removed the bubble "A/D a booking request" and its line from our existing diagram image, because D-06 dropped owner approval. Everything else in the diagram is unchanged; I checked the new image before uploading it.
### 2026-11-24 — Claude — Krish

**Goal:** Apply our lecturer's feedback on the Lab 1 report.

**Prompt:**
> [pasted the lecturer's feedback and uploaded our repository] my professor reviewed and gave me some feedbacks, Please review this and make the necessary changes

**Kept / changed / rejected, and why:** Claude entered the decisions the lecturer stated in the feedback into decision-log.md (D-01, D-03, D-04, D-05, D-08, D-09, D-13 to D-17, new D-23, D-24), use-cases.md and requirements.md (UC IDs as sources, NFR-01, NFR-03, NFR-04, NFR-07, AC-11.2, AC-17.2, new FR-25 and Q16). It rebuilt our use case diagram with IDs on every use case and the Payment Provider linked to UC-01, UC-02 and UC-03, and made the AI marker in reference-app-lab1.md match this log. The new non-happy-path criteria AC-04.3, AC-16.3, AC-18.3 and the criteria of FR-25 are left as placeholders; I will write them myself before Lab 4.

## Lab 2
### 2026-11-24 — Claude — Krish

**Goal:** Coaching for the Lab 2 preparation (domain model, four lists, sequence diagram).

**Prompt:**
> Guide me through the lab [uploaded the Lab 2 sheet] — then step-by-step coaching

**Kept / changed / rejected, and why:** Claude offered options for concepts, associations, multiplicities, attributes, invariants, responsibilities, lifelines and messages; I picked them and changed several after its feedback (removed HotelManager, removed date of birth, moved two invariants from Hotel to Cancellation and Review, chose UC-01 for the sequence diagram). Claude formatted my choices into domain-model.md, typed the concept boxes into a draw.io starter file, added the multiplicity labels from my association table, and made an empty skeleton (lifelines, alt frame) for the sequence diagram. I drew the associations in the domain model and all messages in the sequence diagram myself.

### 2026-12-02 — Claude — Urbee

**Goal:** Plan and finish the Lab 2 report: reference app analysis (R2), critique of our domain model and sequence diagram, help with the review issues.

**Prompt:**
> guide me for the lab report of my 2nd lab, and here is the directions, if anything or any info is missing ask me to provide [pasted the R1/R2 report instructions]

Follow-up prompts in the same session: shared our domain model and sequence diagram for checking, pasted the three review issues, asked for simple step-by-step directions.

**Kept / changed / rejected, and why:** Claude read the reference app's source and drafted reference-app-lab2.md (domain classes, behaviour table, Mermaid sketch, comparison, double-booking rule) with file and class names as evidence; I checked the claims against the code. Claude critiqued our domain model (missing multiplicities, missing Owner/Guest–Cancellation associations) and our sequence diagram (messages without an association, notation); we decided the fixes ourselves: :RoomType lifeline for the price, release(dates) sent by the Guest, Booking 0..* — 1 Room kept (issue #1). Claude suggested the wording of our replies to the review issues. Claude explained how to derive the class diagram; we drew it ourselves.

### 2026-12-03 — ChatGPT — Urbee

**Goal:** Redraw our UC-01 sequence diagram with the changes we decided after the review.

**Prompt:**
> please check the diagram I made attached here and suggest fix if there is any

**Kept / changed / rejected, and why:** ChatGPT generated the draw.io file from our list of lifelines and messages. The changes are our decisions after Claude's critique: a :RoomType lifeline so the price follows Room — RoomType — PriceRate, release(dates) sent by the Guest, [hold ok] as a guard, declined as a dashed reply. We checked every message against our domain model. 

## Lab 3
### 2026-12-15 — Claude — Krish

**Goal:** Lab 3 preparation and setup.

**Prompt:**
> help me figure out this task [Lab 3 sheet, our repo, lecture slides]

**Kept / changed / rejected, and why:** Claude explained the task, helped me
install JDK 21 and understand the concepts. We kept Observer (Krish) and Decorator (Urbee) and reviewed it and asked to review our proposed patterns. 
## Lab 4
