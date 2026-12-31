
const paths={bag:'M5 7h14l2 14H3L5 7ZM9 10V6a3 3 0 0 1 6 0v4',heart:'M12 21 3 12C-2 5 7 0 12 6 17 0 26 5 21 12Z',search:'M18 10a8 8 0 1 1-16 0 8 8 0 1 1 16 0M16 16l6 6',arrow:'M3 12h18m-7-7 7 7-7 7',plus:'M12 5v14M5 12h14',close:'M5 5l14 14M19 5 5 19'};
const icon=k=>'<svg aria-hidden="true" viewBox="0 0 24 24"><path d="'+paths[k]+'"/></svg>';
document.querySelectorAll('[data-i]').forEach(e=>e.innerHTML=icon(e.dataset.i));
const $ = id => document.getElementById(id);
const esc = value => String(value ?? '').replaceAll('&','&amp;').replaceAll('<','&lt;').replaceAll('>','&gt;').replaceAll('"','&quot;');
const money = value => Number(value).toLocaleString('en-US',{style:'currency',currency:'USD'});
const photo = p => 'images/products/' + (/^[\w.-]+\.jpg$/i.test(p.imageUrl) ? p.imageUrl : 'no-image.jpg');
document.addEventListener('error', event => {
    if(event.target.tagName === 'IMG' && !event.target.src.endsWith('no-image.jpg')) event.target.src = 'images/products/no-image.jpg';
},true);
let products=[], categories=[], spotlight, category='all', params=new URLSearchParams();
let busy=false, timer, sequence=0, cart={items:{},total:0};
const likes=new Set(JSON.parse(localStorage.getItem('easyshop-favorites')||'[]'));
function show(title,html){
    $('notice').hidden=true;
    $('title').textContent=title;
    $('content').innerHTML=html+'<p id="feedback" class="error" role="alert"></p>';
    if(!$('modal').open) $('modal').showModal();
    $('modal').scrollTop=0;
}
function notify(message,action){
    const n=$('notice');
    n.onclick=action||(()=>n.hidden=true);
    n.textContent=message;
    n.hidden=false;
    clearTimeout(timer);
    timer=setTimeout(()=>n.hidden=true,4000);
}
function updateCart(data){
    cart=data||{items:{},total:0};
    $('count').textContent=Object.values(cart.items).reduce((sum,line)=>sum+line.quantity,0);
    $('account').textContent=session.name||'Sign in';
}
function logout(){
    setSession();
    updateCart();
    $('modal').close();
}
async function run(action,message){
    if(busy)return;
    busy=true;
    const buttons=[...document.querySelectorAll('dialog button:not([disabled])')];
    buttons.forEach(b=>b.disabled=true);
    try{await action()}
    catch(e){
        if(e.expired){logout();notify('Session expired. Sign in again.',()=>auth());return}
        const text=e.status ? message+' ('+e.status+')' : 'Connection problem. Check the API and refresh before retrying.';
        if($('modal').open)$('feedback').textContent=text;
        else notify(text);
    }finally{
        buttons.forEach(b=>b.disabled=false);
        busy=false;
    }
}
$('modal').oncancel=e=>{if(busy)e.preventDefault()};
function resetShop(){
    $('low').value=$('high').value=$('query').value='';
    $('sort').selectedIndex=$('sub').selectedIndex=0;
    $('advanced').hidden=true;
    category='all';
    params=new URLSearchParams();
    loadProducts();
    scrollTo(0,0);
}
function choose(c){
    category=String(c);
    $('query').value='';
    if(c==='all'||c==='saved')params.delete('cat');
    else params.set('cat',category);
    loadProducts();
}
function applyFilters(){
    const a=$('low'),b=$('high');
    if(!a.reportValidity()||!b.reportValidity()) return;
    if(a.value && b.value && +a.value>+b.value)return notify('Minimum price must be below or equal to maximum.');
    for(const [key,val] of [['minPrice',a.value],['maxPrice',b.value],['subCategory',$('sub').value]]){
        if(val)params.set(key,val);else params.delete(key);
    }
    loadProducts();
}
async function loadProducts(initial=false){
    const ticket=++sequence;
    $('status').textContent='Loading products…';
    try{
        const data=await api.products(params);
        if(ticket!==sequence)return;
        products=data;
        if(initial){
            const values=[...new Set(data.map(p=>p.subCategory).filter(Boolean))].sort();
            $('sub').innerHTML='<option value="">All subcategories</option>'+values.map(s=>`<option>${esc(s)}</option>`).join('');
        }
        $('status').textContent='';
        render();
    }catch{
        if(ticket!==sequence)return;
        $('hero').hidden=true;
        $('grid').innerHTML='';
        $('status').innerHTML='Cannot load products. Start the API on port 8080. <button onclick="start()">Retry</button>';
    }
}
function like(id){
    likes.has(id)?likes.delete(id):likes.add(id);
    localStorage.setItem('easyshop-favorites',JSON.stringify([...likes]));
    render();
}
function render(){
    const term=$('query').value.trim().toLowerCase();
    const tabs=[['all','All'],...categories.map(c=>[String(c.categoryId),c.name]),['saved','Saved']];
    $('heading').textContent=term?'Search results':category==='all'?'Shop all':tabs.find(t=>t[0]===category)?.[1];
    $('filters').innerHTML=tabs.map(([id,name])=>`<button class="chip ${id===category?'active':''}" onclick="choose('${id}')">${esc(name)}</button>`).join('')+
       '<button class="chip" onclick="document.getElementById(\'advanced\').hidden=!document.getElementById(\'advanced\').hidden">Filters '+(params.size-(params.has('cat')?1:0)||'')+'</button>';
    $('saved').classList.toggle('love',category==='saved');
    let list=products.filter(p=>(category!=='saved'||likes.has(p.productId))&&[p.name,p.subCategory,p.description].join(' ').toLowerCase().includes(term));
    const order=$('sort').selectedIndex;
    const priority=['mens-watch.jpg','speaker.jpg','coffee-maker.jpg','mens-sneakers.jpg'];
    const rank=p=>priority.includes(p.imageUrl)?priority.indexOf(p.imageUrl):10;
    list.sort((a,b)=>order?(a.price-b.price)*(order===1?1:-1):rank(a)-rank(b));
    const pick=products.find(p=>p.imageUrl==='headphones.jpg');
    $('hero').hidden=!!term||!!params.size||category!=='all'||!pick;
    if(pick){
        spotlight=pick.productId;
        $('hero').querySelector('p').textContent=pick.name+' · '+money(pick.price);
    }
    $('empty').hidden=!!list.length;
    $('grid').innerHTML=list.map(p=>{
        const id=p.productId, name=esc(p.name);
        const cat=categories.find(c=>c.categoryId===p.categoryId);
        return `<article>
        <button class="photo" onclick="details(${id})"><img loading="lazy" src="${photo(p)}" alt="${name}"></button>
        <button aria-label="Save ${name}" aria-pressed="${likes.has(id)}" class="heart ${likes.has(id)?'love':''}" onclick="like(${id})">${icon('heart')}</button>
        <small>${esc(cat?.name)}${p.featured?' · Featured':''}</small>
        <button class="title" onclick="details(${id})">${name}</button>
        <div class="row spread"><strong>${money(p.price)}</strong>${p.stock>0?`<button class="round" aria-label="Add ${name}" onclick="add(${id})">${icon('plus')}</button>`:'<span class="muted">Sold out</span>'}</div></article>`;
    }).join('');
}
function details(id){
    const p=products.find(item=>item.productId===id);
    show(p.name,`<img class="detail" src="${photo(p)}" alt="${esc(p.name)}"><strong>${money(p.price)}</strong><p>${esc(p.description)}</p>
    <span class="muted">${esc(p.subCategory)} · ${p.stock} in stock</span><button class="primary wide" ${p.stock>0?'':'disabled'} onclick="add(${id})">${p.stock>0?'Add to cart':'Sold out'}</button>`);
}
async function template(name){
    const response=await fetch('templates/'+name+'.html');
    if(!response.ok)throw new Error('Template unavailable');
    return response.text();
}
async function auth(register=false,after){
    show(register?'Create account':'Sign in',await template('login-form'));
    const form=$('authForm');
    $('confirmLabel').hidden=!register;
    form.elements.confirmPassword.required=register;
    if(register){
        $('submitLogin').textContent='Create account';
        $('switchLogin').textContent='Already registered? Sign in';
        form.elements.password.autocomplete='new-password';
    }
    $('switchLogin').onclick=()=>auth(!register,after);
    form.onsubmit=e=>{
        e.preventDefault();
        const data=Object.fromEntries(new FormData(form));
        if(register&&data.password!==data.confirmPassword){
            $('feedback').textContent='Passwords must match.';
            return;
        }
        run(async()=>{
            if(register)await api.register(data);
            const result=await api.login({username:data.username,password:data.password});
            if(!result.token)throw new Error();
            setSession({name:data.username,token:result.token});
            updateCart(await api.cart());
            $('modal').close();
            if(after)await after();
            else if(register)await profilePage();
            else notify('Signed in');
        },register?'Check your details or try signing in.':'Sign-in failed. Check your username and password.');
    };
}
function accountPage(){
    if(!session.token)return auth();
    run(()=>profilePage(),'Could not load your profile.');
}
async function profilePage(reviewAfter=false){
    const [profile,html]=await Promise.all([api.profile(),template('profile')]);
    show('Your profile',html+'<button class="space" onclick="logout()">Sign out</button>');
    const form=$('profileForm');
    for(const input of form.querySelectorAll('input'))input.value=profile[input.name]||'';
    if(reviewAfter)form.querySelector('button').textContent='Save and review order';
    form.onsubmit=e=>{
        e.preventDefault();
        const data=Object.fromEntries([...new FormData(form)].map(([key,value])=>[key,value.trim()]));
        if(Object.values(data).some(v=>!v)){
            $('feedback').textContent='Complete all profile fields.';
            return;
        }
        run(async()=>{
            await api.update(data);
            if(reviewAfter)await review();
            else{$('modal').close();notify('Profile saved')}
        },'Could not save profile. Check your information.');
    };
}
async function addItem(id){
    updateCart(await api.add(id));
    if($('modal').open)drawCart();
    else notify('Added to cart · View cart →',basket);
}
function add(id){
    if(!session.token)return auth(false,()=>addItem(id));
    run(()=>addItem(id),'Could not add this product.');
}
async function loadCart(){
    updateCart(await api.cart());
    drawCart();
}
function basket(){
    if(!session.token)return auth(false,loadCart);
    run(loadCart,'Could not load cart.');
}
function change(id,qty){
    if(qty<1)return;
    run(async()=>{
        updateCart(await api.quantity(id,qty));
        drawCart();
    },'Could not update quantity.');
}
function clearCart(){
    run(async()=>{
        await api.clear();
        updateCart();
        drawCart();
    },'Could not clear cart.');
}
function lines(edit){
    return Object.values(cart.items).map(line=>{
        const p=line.product,q=line.quantity;
        return `<div class="row line"><img src="${photo(p)}" alt=""><div><b>${esc(p.name)}</b>
        ${edit?`<div class="row space"><button aria-label="Decrease quantity" ${q<=1?'disabled':''} onclick="change(${p.productId},${q-1})">−</button>${q}<button aria-label="Increase quantity" ${q>=p.stock?'disabled':''} onclick="change(${p.productId},${q+1})">+</button></div>`:`<p>Qty ${q}</p>`}</div><b>${money(line.lineTotal)}</b></div>`;
    }).join('')+`<div class="row spread space">Subtotal<b>${money(cart.total)}</b></div>`;
}
function drawCart(){
    if(!Object.keys(cart.items).length)return show('Your cart','<p>Your cart is empty.</p><button class="wide primary" onclick="modal.close()">Continue shopping</button>');
    show('Your cart',lines(true)+'<button class="primary wide" id="checkout">Checkout →</button><button class="space muted" onclick="clearCart()">Clear cart</button>');
    $('checkout').onclick=()=>run(review,'Could not load your shipping address.');
}
async function review(){
    const p=await api.profile();
    if(![p.address,p.city,p.state,p.zip].every(v=>v?.trim()))return profilePage(true);
    // The EasyShop Order model currently applies a flat five dollar shipping charge.
    show('Review order',lines(false)+`<div class="row spread space">Shipping<b>$5.00</b></div>
    <div class="row spread space"><strong>Total</strong><strong>${money(Number(cart.total)+5)}</strong></div>
    <p>Ship to<br>${esc(p.address)}<br>${esc(p.city)}, ${esc(p.state)} ${esc(p.zip)}</p>
    <button id="edit">Edit address</button><button class="primary wide" onclick="placeOrder()">Place order</button><button class="space" onclick="drawCart()">Back to cart</button>`);
    $('edit').onclick=()=>run(()=>profilePage(true),'Could not open profile.');
}
function placeOrder(){
    run(async()=>{
        const order=await api.checkout();
        const total=Number(cart.total)+Number(order.shippingAmount??5);
        updateCart();
        show('Order confirmed',`<p>Order #${esc(order.orderId)} · ${money(total)}</p>
        <p>Shipping to ${esc(order.address)}, ${esc(order.city)}, ${esc(order.state)} ${esc(order.zip)}</p>
        <button class="primary wide" onclick="modal.close()">Continue shopping</button>`);
    },'Order could not be confirmed. Check your cart before retrying.');
}
async function start(){
    updateCart();
    try{
        categories=await api.categories();
        await loadProducts(true);
    }catch{
        $('status').innerHTML='Start the EasyShop API on port 8080. <button onclick="start()">Retry</button>';
    }
    if(session.token)run(async()=>updateCart(await api.cart()),'Could not load cart.');
}
start();
