# GitHub guide for beginners (team of 5)

**Golden rules**
1. Never work directly on `main`. Work on your own **branch**.
2. Only edit **your own files**. If you must change a shared file (User, Role), tell the team first.
3. `pull` before you start, `push` when you finish.

---

## Part A — Team leader does this ONCE

1. Go to github.com → **New repository** → name it `ting-portal` → **Private** → tick **Add a README** → **Create**.
2. **Settings → Collaborators → Add people** → add each teammate by GitHub username/email. Everyone must accept the email invite.
3. (Optional but good) **Settings → Branches → Add rule** for `main` → tick *Require a pull request before merging*. This stops accidents.
4. Upload the starter project: on your computer, open a terminal in the project folder and run:
   ```
   git init
   git add .
   git commit -m "Starter project with Task 3"
   git branch -M main
   git remote add origin https://github.com/<leader-username>/ting-portal.git
   git pull origin main --allow-unrelated-histories
   git push -u origin main
   ```

## Part B — Every student does this ONCE

1. Install **Git** (git-scm.com) — or **GitHub Desktop** (desktop.github.com) if you prefer buttons over commands.
2. Tell Git who you are:
   ```
   git config --global user.name "Your Name"
   git config --global user.email "you@example.com"
   ```
   (Use the same email as your GitHub account so your commits count.)
3. Download the project:
   ```
   git clone https://github.com/<leader-username>/ting-portal.git
   cd ting-portal
   ```
   When asked to sign in, use your GitHub account (a browser window opens).

## Part C — Every time you add code (the daily routine)

```
git checkout main
git pull                              # get everyone's latest work
git checkout -b task3-client-actions  # make YOUR branch (first time only)
```
Now write code in your files. When something works:
```
git status                            # see what changed
git add .                             # choose everything for the next save
git commit -m "Add ClientActionService and tests"
git push -u origin task3-client-actions
```
Next, on github.com click the green **Compare & pull request** button → **Create pull request** → ask a teammate to **review** → **Merge pull request**.

After the merge, update your computer:
```
git checkout main
git pull
```
To keep working, go back to your branch and bring in the new work: `git checkout task3-client-actions` then `git merge main`.

Branch names to use: `task1-project-info`, `task2-deadlines`, `task3-client-actions`, `task4-file-upload`, `task5-deliverables`.

## Good commit messages
Short and clear: `Fix blank response check`, `Add file size validation`. Commit small and often — every student must have commits (it is a shared task).

## When something goes wrong
| Problem | Fix |
|---|---|
| `rejected ... fetch first` when pushing | Run `git pull`, then `git push` again |
| **Merge conflict** | Open the file, find `<<<<<<<` / `=======` / `>>>>>>>`, keep the right lines, delete the markers, then `git add .` and `git commit` |
| Committed to `main` by mistake (not pushed yet) | `git branch my-branch` then `git reset --hard origin/main`, and continue on `my-branch` |
| Not sure what state you're in | `git status` — it tells you what to do next |

## Shared tasks checklist
- [ ] Everyone makes commits (check **Insights → Contributors** on GitHub).
- [ ] Everyone adds her part of the Gantt chart (keep the file in a `docs/` folder, e.g. `docs/gantt.xlsx`; one person edits at a time, or each adds her own rows and the leader merges).
- [ ] Everyone joins final system testing (record results in `docs/test-results.md`).
- [ ] Everyone fixes bugs in her **own** code: open an **Issue** for each bug, assign it to the owner, close it from your pull request by writing `Fixes #12` in the description.
