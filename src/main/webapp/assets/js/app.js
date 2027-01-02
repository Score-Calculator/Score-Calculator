/**
 * Script commun à toutes les pages.
 * Pour l'instant : le bouton « Menu » des petits écrans.
 */
class NavToggle
{
    constructor(button, header)
    {
        this.button = button;
        this.header = header;
        this.button.addEventListener('click', () => this.toggle());
    }

    toggle()
    {
        const open = this.header.classList.toggle('nav-open');
        this.button.setAttribute('aria-expanded', String(open));
    }
}

// Indique au CSS que JavaScript fonctionne (le menu n'est replié que dans ce cas)
document.documentElement.classList.add('js');

for (const button of document.querySelectorAll('[data-nav-toggle]'))
{
    new NavToggle(button, button.closest('.site-header'));
}
