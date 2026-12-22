const slides = document.querySelectorAll('.slide');
const dots = document.querySelectorAll('.dots button');
let index = 0;
function show(n) {
  index = (n + slides.length) % slides.length;
  slides.forEach((slide,i) => slide.hidden = i !== index);
  dots.forEach((dot,i) => dot.classList.toggle('active',i===index));
}
dots.forEach((dot,i) => dot.onclick = () => show(i));
document.querySelector('#next')?.addEventListener('click',()=>show(index+1));
document.querySelector('#prev')?.addEventListener('click',()=>show(index-1));
document.querySelectorAll('[data-confirm]').forEach(form=>{
  form.onsubmit = () => confirm(form.dataset.confirm);
});
const timers = document.querySelectorAll('[data-until]');
function tick(){
  timers.forEach(el=>{
    const s = Math.ceil((Date.parse(el.dataset.until)-Date.now())/1000);
    el.textContent = s<=0 ? 'Süre doldu' : Math.floor(s/60)+':'+String(s%60).padStart(2,'0');
    if(s<=0 && location.pathname.endsWith('checkout')) location.replace(location.pathname.replace('/checkout',''));
    else if(s<=0) location.reload();
  });
}
if(timers.length){tick();setInterval(tick,1000);}
