(function () {
    const passwordInput = document.getElementById('password');
    const requirements = document.getElementById('passwordRequirements');
    if (!passwordInput || !requirements) {
        return;
    }

    const validators = {
        length: function (value) { return value.length >= 10; },
        upper: function (value) { return /[A-Z]/.test(value); },
        lower: function (value) { return /[a-z]/.test(value); },
        digit: function (value) { return /[0-9]/.test(value); },
        symbol: function (value) { return /[^A-Za-z0-9]/.test(value); }
    };

    const items = requirements.querySelectorAll('li[data-rule]');
    function updateRequirements() {
        const value = passwordInput.value || '';
        items.forEach(function (item) {
            const rule = item.getAttribute('data-rule');
            const isMet = validators[rule](value);
            item.classList.toggle('met', isMet);
        });
    }

    passwordInput.addEventListener('input', updateRequirements);
    updateRequirements();
})();
