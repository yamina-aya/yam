(function () {
    const phoneInput = document.getElementById('phoneNumber');
    if (!phoneInput || phoneInput.hasAttribute('readonly')) {
        return;
    }

    function sanitizePhoneValue() {
        phoneInput.value = (phoneInput.value || '').replace(/\D/g, '');
    }

    phoneInput.addEventListener('keydown', function (event) {
        const controlKeys = [
            'Backspace', 'Delete', 'ArrowLeft', 'ArrowRight', 'Tab', 'Home', 'End'
        ];
        if (controlKeys.includes(event.key) || event.ctrlKey || event.metaKey) {
            return;
        }
        if (!/^[0-9]$/.test(event.key)) {
            event.preventDefault();
        }
    });

    phoneInput.addEventListener('input', sanitizePhoneValue);
    phoneInput.addEventListener('blur', sanitizePhoneValue);
    sanitizePhoneValue();
})();
