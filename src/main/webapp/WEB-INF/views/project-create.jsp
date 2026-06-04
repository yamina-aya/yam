<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title>Create Project</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/project-dashboard.css" />
    
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/topbar.css" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/project-create.css" />
</head>
<body>
<%@ include file="header.jspf" %>
<main class="dashboard-layout">
    <aside id="sidebar" class="sidebar expanded">
        <button id="sidebarToggle" type="button" class="sidebar-toggle" aria-expanded="true" aria-controls="sidebarNav">
            ☰
        </button>
        <nav id="sidebarNav" class="sidebar-nav">
            <a href="${pageContext.request.contextPath}/project/dashboard" class="nav-link">All Projects</a>
            <a href="${pageContext.request.contextPath}/project/mine" class="nav-link">My Projects</a>
            <a href="${pageContext.request.contextPath}/owner/requests" class="nav-link">My Requests</a>
            <a href="${pageContext.request.contextPath}/project/create" class="nav-link active">Create Project</a>
            <a href="${pageContext.request.contextPath}/reclamation" class="nav-link">Complaints</a>
                        <a href="${pageContext.request.contextPath}/profile" class="nav-link">Profile</a>
            
            
        </nav>
    </aside>
    <section class="dashboard-container">
        <section class="project-card">
        <div class="page-header">
            <div class="page-header-text">
                <h1>Create a Project</h1>
                <p class="subtitle">Fill in your project details to publish it for sponsors and collaborators.</p>
            </div>
            <a class="button secondary" href="${pageContext.request.contextPath}/profile">Back to profile</a>
        </div>

        <c:if test="${param.created eq '1'}">
            <p class="success">Project created successfully.</p>
        </c:if>

        <c:if test="${not empty errors}">
            <div class="error">
                <p>Please fix the following:</p>
                <ul>
                    <c:forEach var="error" items="${errors}">
                        <li><c:out value="${error}" /></li>
                    </c:forEach>
                </ul>
            </div>
        </c:if>

        <form method="post" action="${pageContext.request.contextPath}/project/create" autocomplete="off" novalidate>
            <input type="hidden" name="csrfToken" value="${csrfToken}" />

            <!-- PROJECT INFORMATION -->
            <fieldset class="form-section">
                <legend>Project Information</legend>

                <div class="grid two-col">
                    <div class="row">
                        <label for="projectName">Project name</label>
                        <input id="projectName" name="projectName" type="text" maxlength="150" required
                               value="${fn:escapeXml(projectName)}" />
                        <div class="hint">Project name must be unique.</div>
                    </div>
                    <div class="row">
                        <label for="owner">Owner</label>
                        <input id="owner" type="text" readonly class="readonly" value="${fn:escapeXml(ownerUsername)}" />
                    </div>
                </div>

                <div class="row">
                    <label for="projectDescription">Project description</label>
                    <textarea id="projectDescription" name="projectDescription" rows="5" maxlength="5000" required><c:out value="${projectDescription}" /></textarea>
                </div>

                <div class="grid three-col">
                    <div class="row">
                        <label for="projectType">Type</label>
                        <select id="projectType" name="projectType" required>
                            <option value="" <c:if test="${empty projectType}">selected</c:if>>Select type</option>
                            <c:forEach var="typeOption" items="${projectTypeOptions}">
                                <option value="${fn:escapeXml(typeOption)}"
                                        <c:if test="${projectType eq typeOption}">selected</c:if>>
                                    <c:out value="${typeOption}" />
                                </option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="row">
                        <label for="projectCategory">Category</label>
                        <select id="projectCategory" name="projectCategory" required>
                            <option value="" <c:if test="${empty projectCategory}">selected</c:if>>Select category</option>
                            <c:forEach var="categoryOption" items="${projectCategoryOptions}">
                                <option value="${fn:escapeXml(categoryOption)}"
                                        <c:if test="${projectCategory eq categoryOption}">selected</c:if>>
                                    <c:out value="${categoryOption}" />
                                </option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="row">
                        <label for="region">Region (Wilaya)</label>
                        <select id="region" name="region" required>
                            <option value="" <c:if test="${empty region}">selected</c:if>>Select wilaya</option>
                            <c:forEach var="regionOption" items="${regionOptions}">
                                <option value="${fn:escapeXml(regionOption)}"
                                        <c:if test="${region eq regionOption}">selected</c:if>>
                                    <c:out value="${regionOption}" />
                                </option>
                            </c:forEach>
                        </select>
                    </div>
                </div>
            </fieldset>

            <!-- BUDGET & FUNDING -->
            <fieldset class="form-section">
                <legend>Budget &amp; Funding</legend>

                <div class="grid four-col">
                    <div class="row">
                        <label for="estimatedBudget">Estimated budget</label>
                        <input id="estimatedBudget" name="estimatedBudget" type="number" min="0" step="0.01" required
                               value="${fn:escapeXml(estimatedBudget)}" />
                    </div>
                    <div class="row">
                        <label for="currency">Currency</label>
                        <select id="currency" name="currency" required>
                            <option value="" <c:if test="${empty currency}">selected</c:if>>Select currency</option>
                            <c:forEach var="currencyOption" items="${currencyOptions}">
                                <option value="${fn:escapeXml(currencyOption)}"
                                        <c:if test="${currency eq currencyOption}">selected</c:if>>
                                    <c:out value="${currencyOption}" />
                                </option>
                            </c:forEach>
                        </select>
                        <div class="hint">Choose from the allowed list only.</div>
                    </div>
                    <div class="row">
                        <label for="minContribution">Min contribution</label>
                        <input id="minContribution" name="minContribution" type="number" min="0" step="0.01"
                               value="${fn:escapeXml(minContribution)}" />
                    </div>
                    <div class="row">
                        <label for="maxContribution">Max contribution</label>
                        <input id="maxContribution" name="maxContribution" type="number" min="0" step="0.01"
                               value="${fn:escapeXml(maxContribution)}" />
                    </div>
                </div>

                <div class="grid four-col">
                    <div class="row">
                        <label for="targetDate">Target date</label>
                        <input id="targetDate" name="targetDate" type="date" required
                               value="${fn:escapeXml(targetDate)}" />
                    </div>
                    <div class="row">
                        <label for="fundingModel">Funding model</label>
                        <select id="fundingModel" name="fundingModel" required>
                            <option value="" <c:if test="${empty fundingModel}">selected</c:if>>Select</option>
                            <option value="FLEXIBLE"       <c:if test="${fundingModel eq 'FLEXIBLE'}">selected</c:if>>Flexible</option>
                            <option value="ALL_OR_NOTHING" <c:if test="${fundingModel eq 'ALL_OR_NOTHING'}">selected</c:if>>All or nothing</option>
                        </select>
                    </div>
                    <div class="row">
                        <label for="visibility">Visibility</label>
                        <select id="visibility" name="visibility" required>
                            <option value="" <c:if test="${empty visibility}">selected</c:if>>Select</option>
                            <option value="PUBLIC"      <c:if test="${visibility eq 'PUBLIC'}">selected</c:if>>Public</option>
                            <option value="PRIVATE"     <c:if test="${visibility eq 'PRIVATE'}">selected</c:if>>Private</option>
                            <option value="INVITE_ONLY" <c:if test="${visibility eq 'INVITE_ONLY'}">selected</c:if>>Invite only</option>
                        </select>
                    </div>
                    <div class="row">
                        <label for="contactPreference">Contact preference</label>
                        <select id="contactPreference" name="contactPreference" required>
                            <option value="" <c:if test="${empty contactPreference}">selected</c:if>>Select</option>
                            <option value="IN_APP_ONLY"           <c:if test="${contactPreference eq 'IN_APP_ONLY'}">selected</c:if>>In-app only</option>
                            <option value="EMAIL_AFTER_AGREEMENT" <c:if test="${contactPreference eq 'EMAIL_AFTER_AGREEMENT'}">selected</c:if>>Email after agreement</option>
                            <option value="PHONE_AFTER_AGREEMENT" <c:if test="${contactPreference eq 'PHONE_AFTER_AGREEMENT'}">selected</c:if>>Phone after agreement</option>
                        </select>
                    </div>
                </div>
            </fieldset>

            <!-- TEAM
                 Flow:
                   1. Page loads       → size input + Confirm button both DISABLED
                   2. Check checkbox   → size input + Confirm button ENABLED
                   3. Click Confirm    → validate range, dynamically render member fields
                   4. Uncheck checkbox → reset everything
            -->
          <%--   <fieldset class="form-section">
                <legend>Team</legend>

                <%-- Resolve safe server-side defaults once 
                <c:set var="safeMinTeam"   value="${not empty minSharedTeamSize        ? minSharedTeamSize        : 2}"  />
                <c:set var="safeMaxTeam"   value="${not empty maxSharedTeamSize        ? maxSharedTeamSize        : 10}" />
                <c:set var="safeFirstSlot" value="${not empty firstAdditionalOwnerSlot ? firstAdditionalOwnerSlot : 2}"  />

                1. Checkbox 
                <div class="inline-row">
                    <label class="checkbox-label" for="sharedProject">
                        <input id="sharedProject" name="sharedProject" type="checkbox"
                               <c:if test="${sharedProject eq 'on'}">checked</c:if> />
                        This is a shared project
                    </label>
                </div>

                <%-- 2. Team size row — always in the DOM, disabled state controlled by JS 
                <div class="row" style="margin-top:0.75rem;">
                    <label for="teamSize">
                        Team size (includes you &mdash; min <c:out value="${safeMinTeam}" />,
                        max <c:out value="${safeMaxTeam}" />)
                    </label>
                    <div class="inline-row">
                        <input id="teamSize" name="teamSize" type="number"
                               min="${safeMinTeam}" max="${safeMaxTeam}" step="1"
                               value="${fn:escapeXml(teamSize)}"
                               <c:if test="${sharedProject ne 'on'}">disabled</c:if> />
                        <button id="confirmTeamSize" type="button" class="button secondary"
                                <c:if test="${sharedProject ne 'on'}">disabled</c:if>>Confirm</button>
                    </div>
                    <div class="hint">Enter the total team size including yourself, then click Confirm.</div>
                </div>

                <%-- 3. Member slots — hidden until Confirm is clicked (or server-side repopulation)  
                <div id="ownerSlotsSection"
                     <c:if test="${empty teamSizeInt or teamSizeInt lt safeMinTeam}">hidden</c:if>>
                    <div class="owner-slots-title">Team members by username</div>
                    <div id="ownerSlotsContainer">
                        <%-- Server-side repopulation after a failed form submit --%>
                        <c:if test="${sharedProject eq 'on' and not empty teamSizeInt and teamSizeInt ge safeMinTeam}">
                            <c:forEach var="slot" begin="${safeFirstSlot}" end="${teamSizeInt}">
                                <c:set var="slotKey" value="ownerUsername_${slot}" />
                                <div class="owner-slot-card">
                                    <h3>Member #<c:out value="${slot - 1}" /></h3>
                                    <div class="row">
                                        <label for="ownerUsername_${slot}">Username</label>
                                        <input id="ownerUsername_${slot}" name="ownerUsername_${slot}"
                                               type="text" maxlength="50" required
                                               value="${fn:escapeXml(param[slotKey])}" />
                                    </div>
                                </div>
                            </c:forEach>
                        </c:if>
                    </div>
                </div>

             <%--   Hidden carriers so previously typed usernames survive a failed submit --%>
                <c:forEach var="slot" begin="${safeFirstSlot}" end="${safeMaxTeam}">
                    <c:set var="slotKey" value="ownerUsername_${slot}" />
                    <input type="hidden" id="existingOwnerUsername_${slot}"
                           value="${fn:escapeXml(param[slotKey])}" />
                </c:forEach>
            </fieldset>

            <!-- VISIBILITY & LINKS -->
            <fieldset class="form-section">
                <legend>Visibility &amp; Links</legend>

                <div class="grid three-col">
                    <div class="row">
                        <label for="websiteUrl">Website URL</label>
                        <input id="websiteUrl" name="websiteUrl" type="url" maxlength="255"
                               value="${fn:escapeXml(websiteUrl)}" />
                    </div>
                    <div class="row">
                        <label for="repoUrl">Repository URL</label>
                        <input id="repoUrl" name="repoUrl" type="url" maxlength="255"
                               value="${fn:escapeXml(repoUrl)}" />
                    </div>
                    <div class="row">
                        <label for="tags">Tags / keywords</label>
                        <input id="tags" name="tags" type="text" maxlength="500"
                               value="${fn:escapeXml(tags)}"
                               placeholder="innovation, ai, community" />
                    </div>
                </div>
            </fieldset>

            <div class="actions">
                <button type="submit">Create project</button>
            </div>
        </form>
        </section>
    </section>
</main>

<script src="${pageContext.request.contextPath}/static/js/sidebar.js"></script>
<script>
(function () {
    /*
     * Read EL values into JS safely.
     * Wrapping in parseInt('${expr}', 10) means a missing/empty EL value
     * produces NaN (handled by ||) rather than a bare syntax error  const x = ;
     */
    var MIN_SLOT = parseInt('${safeFirstSlot}', 10) || 2;
    var MIN_TEAM = parseInt('${safeMinTeam}',   10) || 2;
    var MAX_TEAM = parseInt('${safeMaxTeam}',   10) || 10;

    /* Element references */
    var checkbox       = document.getElementById('sharedProject');
    var sizeInput      = document.getElementById('teamSize');
    var confirmBtn     = document.getElementById('confirmTeamSize');
    var slotsSection   = document.getElementById('ownerSlotsSection');
    var slotsContainer = document.getElementById('ownerSlotsContainer');

    if (!checkbox || !sizeInput || !confirmBtn || !slotsSection || !slotsContainer) {
        return; /* elements missing — nothing to wire up */
    }

    /* Collect any previously submitted usernames (repopulation after validation error) */
    var savedValues = {};
    for (var s = MIN_SLOT; s <= MAX_TEAM; s++) {
        var h = document.getElementById('existingOwnerUsername_' + s);
        savedValues[s] = (h && h.value) ? h.value : '';
    }

    /* ── Helpers ─────────────────────────────────────────── */

    function parseSize() {
        var n = parseInt(sizeInput.value, 10);
        return isNaN(n) ? null : n;
    }

    function clearSlots() {
        slotsContainer.innerHTML = '';
        slotsSection.hidden = true;
    }

    function renderSlots(teamSize) {
        slotsContainer.innerHTML = '';
        /*
         * Slots go from MIN_SLOT up to teamSize.
         * E.g. teamSize=3, MIN_SLOT=2  →  slots 2,3  →  Member #1, Member #2
         */
        for (var slot = MIN_SLOT; slot <= teamSize; slot++) {
            var card    = document.createElement('div');
            card.className = 'owner-slot-card';

            var heading = document.createElement('h3');
            heading.textContent = 'Member #' + (slot - 1);

            var row = document.createElement('div');
            row.className = 'row';

            var lbl = document.createElement('label');
            lbl.setAttribute('for', 'ownerUsername_' + slot);
            lbl.textContent = 'Username';

            var inp       = document.createElement('input');
            inp.id        = 'ownerUsername_' + slot;
            inp.name      = 'ownerUsername_' + slot;
            inp.type      = 'text';
            inp.maxLength = 50;
            inp.required  = true;
            if (savedValues[slot]) {
                inp.value = savedValues[slot];
            }

            row.appendChild(lbl);
            row.appendChild(inp);
            card.appendChild(heading);
            card.appendChild(row);
            slotsContainer.appendChild(card);
        }
        slotsSection.hidden = false;
    }

    /* Enable or disable the size field + button as a pair */
    function setEnabled(on) {
        sizeInput.disabled  = !on;
        confirmBtn.disabled = !on;
        if (!on) {
            sizeInput.value = '';
            sizeInput.setCustomValidity('');
            clearSlots();
        }
    }

    /* ── Event listeners ──────────────────────────────────── */

    /* Checkbox → enable/disable size field */
    checkbox.addEventListener('change', function () {
        setEnabled(checkbox.checked);
    });

    /* Typing a new number clears the already-rendered slots so the user
       knows they must re-confirm before the new count takes effect.      */
    sizeInput.addEventListener('input', function () {
        sizeInput.setCustomValidity('');
        clearSlots();
    });

    /* Confirm button → validate then render */
    confirmBtn.addEventListener('click', function () {
        sizeInput.setCustomValidity('');
        var size = parseSize();

        if (size === null || size < MIN_TEAM || size > MAX_TEAM) {
            sizeInput.setCustomValidity(
                'Please enter a whole number between ' + MIN_TEAM + ' and ' + MAX_TEAM + '.'
            );
            sizeInput.reportValidity();
            clearSlots();
            return;
        }

        renderSlots(size);
    });

    /* ── Initialise on page load ─────────────────────────── */
    setEnabled(checkbox.checked);

    /*
     * If the page was reloaded after a failed submit with sharedProject=on,
     * the server already rendered the member slots via JSTL.
     * Just make sure the slots section stays visible.
     */
    if (checkbox.checked) {
        var current = parseSize();
        if (current !== null && current >= MIN_TEAM && current <= MAX_TEAM) {
            slotsSection.hidden = false;
        }
    }
})();
</script>
</body>
</html>
