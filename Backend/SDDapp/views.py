import datetime
from email.mime.multipart import MIMEMultipart
from email.mime.text import MIMEText

from django.core.files.storage import FileSystemStorage
from django.db.models import Q, Max
from django.db.models.expressions import RawSQL
from django.http import HttpResponse, JsonResponse
from django.shortcuts import render

# Create your views here.
from SDDapp.models import *


def log(request):
    return render(request,'index.html')

def log_post(request):
    username  = request.POST['textfield']
    password = request.POST['textfield2']
    res=login.objects.filter(username=username,password=password)
    if res.exists():
        res=res[0]
        request.session['lid']=res.id
        if res.usertype=="admin":
            return HttpResponse("<script>alert('Login success');window.location='/adminhome'</script>")
        elif res.usertype=="doctor":
            return HttpResponse("<script>alert('Login success');window.location='/drhome'</script>")
    else:
        return HttpResponse("<script>alert('User not found');window.location='/'</script>")

def viewdr(request):
    request.session['head']='VIEW REGISTERED DOCTORS'
    data= doctor.objects.filter(LOGIN__usertype="pending")
    return render(request,'admin/view doctor.html',{"doctor":data})

def approve_doc(request,id):
    login.objects.filter(id=id).update(usertype="doctor")
    em=login.objects.get(id=id).username
    import smtplib
    s = smtplib.SMTP(host='smtp.gmail.com', port=587)
    s.starttls()
    s.login("skinvision0@gmail.com", "fixy lyvd jvgi beof")
    msg = MIMEMultipart()  # create a message.........."
    msg['From'] = "skinvision0@gmail.com"
    msg['To'] = em
    msg['Subject'] = "Request Status"
    body = "Your Request is Accepted"
    msg.attach(MIMEText(body, 'plain'))
    s.send_message(msg)
    return HttpResponse("<script>alert('Approved');window.location='/view_approve_dr'</script>")


def reject_doc(request,id):
    login.objects.filter(id=id).update(usertype="reject")
    em = login.objects.get(id=id).username
    import smtplib
    s = smtplib.SMTP(host='smtp.gmail.com', port=587)
    s.starttls()
    s.login("skinvision0@gmail.com", "fixy lyvd jvgi beof")
    msg = MIMEMultipart()  # create a message.........."
    msg['From'] = "skinvision0@gmail.com"
    msg['To'] = em
    msg['Subject'] = "Request Status"
    body = "Your Request is Rejected"
    msg.attach(MIMEText(body, 'plain'))
    s.send_message(msg)
    return HttpResponse("<script>alert('Rejected');window.location='/viewdr'</script>")


def view_approve_dr(request):
    request.session['head']='VIEW APPROVED DOCTORS'
    data = doctor.objects.filter(LOGIN__usertype="doctor")
    return render(request,'admin/view approved dr.html',{"doctor":data})

def view_user(request):
    request.session['head']='VIEW USERS'
    data = user.objects.all()
    return render(request,'admin/view user.html',{"view":data})

def view_review(request):
    request.session['head']='REVIEW'
    data = review.objects.all()
    return render(request,'admin/view review.html',{"review":data})

def view_complaint_reply(request):
    request.session['head']='COMPLAINT & REPLY '
    data = complaint.objects.all()
    return render(request,'admin/view comp&rply.html',{"complaint":data})

def send_reply(request,id):
    request.session['head']='SEND REPLY'
    return render(request,'admin/send reply.html',{"id":id})


def sendrply_post(request,id):
    reply  = request.POST['textarea']
    complaint.objects.filter(id=id).update(reply=reply,rdate=datetime.datetime.now().strftime("%Y-%m-%d"))
    return HttpResponse("<script>alert('Reply added');window.location='/view_complaint_reply#aa'</script>")

def change_pass(request):
    request.session['head']='CHANGE PASSWORD  '
    return render(request,'admin/change pass.html')

def changepw_post(request):
    oldpassword  = request.POST['textfield']
    newpassword = request.POST['textfield2']
    confirmpassword = request.POST['textfield3']
    res=login.objects.filter(id=request.session['lid'],password=oldpassword)
    if res.exists():
        if newpassword == confirmpassword:
            login.objects.filter(id=request.session['lid']).update(password=confirmpassword)
            return HttpResponse("<script>alert('successfull');window.location='/adminhome'</script>")
        return HttpResponse("<script>alert('missmatch');window.location='/change_pass'</script>")

    return HttpResponse("<script>alert('not found');window.location='/change_pass'</script>")


def adminhome(request):
    request.session['head']='HOME'
    return render(request, 'admin/index.html')


#######################################################################################


def register(request):
    request.session['head']=' REGISTER'
    return render(request,'doctor/register.html')

def register_post(request):
    nm=request.POST['name']
    plc=request.POST['place']
    pin=request.POST['pin']
    pst=request.POST['post']
    eml=request.POST['email']
    lati=request.POST['lati']
    longi=request.POST['longi']
    phno=request.POST['phno']
    pswd=request.POST['pass']
    cnfrm=request.POST['confirmpass']
    prf=request.FILES['proof']

    print(lati)
    print(longi)

    d=datetime.datetime.now().strftime("%Y%m%d-%H%M%S")
    fs=FileSystemStorage()
    fs.save(r"C:\Users\Sabi Shahi\PycharmProjects\SDD\SDDapp\static\idproof\\"+d+'.pdf',prf)
    path="/static/idproof/"+d+'.pdf'
    data = login.objects.filter(username=eml)
    if data.exists():
        return HttpResponse("<script>alert('E-mail already exist');window.location='/'</script>")
    else:
        if pswd == cnfrm:
            obj = login()
            obj.username = eml
            obj.password=cnfrm
            obj.usertype="pending"
            obj.save()

            ob=doctor()
            ob.LOGIN=obj
            ob.name=nm
            ob.place=plc
            ob.post=pst
            ob.pin=pin
            ob.email=eml
            ob.latitude = lati
            ob.longtitude = longi
            ob.phno=phno
            ob.password=pswd
            ob.confirm=cnfrm
            ob.proof=path
            ob.save()
            return HttpResponse("<script>alert('Registerd');window.location='/'</script>")
        else:
             return HttpResponse("<script>alert('password didnt match');window.location='/'</script>")

def viewpr(request):
    request.session['head']='PROFILE '
    res=doctor.objects.get(LOGIN=request.session['lid'])
    return render(request,'doctor/view profile.html',{"data":res})

def addschd(request):
    request.session['head'] = 'ADD SCHEDULE '
    import datetime
    date = datetime.datetime.now().strftime('%Y-%m-%d')
    return render(request,'doctor/add schedule.html',{'da':date })

def addschd_post(request):
    request.session['head']='Add Schedule '
    dte=request.POST['textfield']
    st=request.POST['textfield2']
    end=request.POST['textfield3']
    token1=request.POST['textfield4']

    i=schedule.objects.filter(starting_time=st,ending_time = end,date = dte,token=token1)
    if i.exists():
        return HttpResponse("<script>alert('this schedule is already exists');window.location='/view_schd#aa'</script>")
    else:
        obj = schedule()
        obj.starting_time = st
        obj.ending_time = end
        obj.status = 'pending'
        obj.date = dte
        obj.token = token1
        obj.DOCTOR = doctor.objects.get(LOGIN=request.session['lid'])
        obj.save()
        return HttpResponse("<script>alert('schedule added');window.location='/view_schd#aa'</script>")


def view_schd(request):
    request.session['head']='SCHEDULES'
    res=schedule.objects.filter(DOCTOR__LOGIN=request.session['lid'],status="pending")
    return render(request,'doctor/view schedule.html',{"data":res})

def edit_schedule(request,id):
    res=schedule.objects.get(id=id)
    return render(request,"doctor/edit.html",{"data":res})

def edit_schd(request,id):
    dte=request.POST['textfield']
    st=request.POST['textfield2']
    end=request.POST['textfield3']
    schedule.objects.filter(id=id).update(date=dte,starting_time=st,ending_time=end)
    return HttpResponse("<script>alert('schedule edited');window.location='/view_schd#aa'</script>")



def delete_schd(request,id):
    schedule.objects.filter(id=id).update(status="cancel")

    b = booking.objects.filter(SCHEDULE=id).update(seen = 'notseen')
    return HttpResponse("<script>alert('schedule cancelled');window.location='/view_schd#aa'</script>")

def viewbook(request):
    request.session['head']='BOOKING '
    res=booking.objects.filter(SCHEDULE__DOCTOR__LOGIN=request.session['lid'],SCHEDULE__date=datetime.datetime.now().strftime("%Y-%m-%d"))
    print(res,"ddddd")
    return render(request,'doctor/view booking.html',{"data":res})

def view_pr_book(request):
    request.session['head']='PREVIOUS BOOKINGS '

    res=booking.objects.filter(Q(SCHEDULE__DOCTOR__LOGIN=request.session['lid']),Q(SCHEDULE__date__lt=datetime.datetime.now().strftime("%Y-%m-%d")))
    return render(request,'doctor/previous book.html',{"data":res})

def view_pr_img_rslt(request,id):
    request.session['rsid']=id
    request.session['head']='RESULT '

    res=result.objects.filter(USER=id)
    print(res,"ressssss")
    return render(request,'doctor/view previous upld img.html',{"data":res})

def send_suggestion(request,id):
    request.session['head']='SEND SUGGESTION'
    return render(request,'doctor/send suggestion.html',{"id":id})

def send_sugg_post(request,id):
    rsid=request.session['rsid']
    sug=request.POST['textarea']
    d=datetime.datetime.now().strftime("%d-%m-%Y")

    result.objects.filter(id=id).update(suggestion=sug,sdate=d)

    return HttpResponse("<script>alert('suggestion sended');window.location='/view_pr_img_rslt/"+str(rsid)+"'</script>")
def view_rw_rtng(request):
    request.session['head']='REVIEW & RATING'
    data=review.objects.filter(DOCTOR__LOGIN=request.session['lid'])
    return render(request,'doctor/view review&rating.html',{"data":data})

def change_pass_dr(request):
    request.session['head']='CHANGE PASSWORD'
    return render(request,'doctor/change pass.html')

def changepw_post_dr(request):
    oldpassword  = request.POST['textfield']
    newpassword = request.POST['textfield2']
    confirmpassword = request.POST['textfield3']
    res=login.objects.filter(id=request.session['lid'],password=oldpassword)
    if res.exists():
        if newpassword == confirmpassword:
            login.objects.filter(id=request.session['lid']).update(password=confirmpassword)
            return HttpResponse("<script>alert('successfull');window.location='/drhome'</script>")
        return HttpResponse("<script>alert('missmatch');window.location='/change_pass_dr'</script>")

    return HttpResponse("<script>alert('not found');window.location='/change_pass_dr'</script>")

def drhome(request):
    request.session['head']='HOME'
    return render(request, 'doctor/index1.html')

#######################################################################################
def usr_login(request):
    uname  = request.POST['username']
    password = request.POST['password']
    data=login.objects.filter(username=uname,password=password)
    if data.exists():
        data=data[0]
        type=data.usertype
        lid=data.id
        uid=user.objects.get(LOGIN=lid).id
        return JsonResponse({"status":"ok","lid":lid,"type":type,"uid":uid})
    else:
        return JsonResponse({"status": None})


def usr_register(request):
    name = request.POST['name']
    email = request.POST['email']
    phno = request.POST['phno']
    PIN = request.POST['PIN']
    place = request.POST['place']
    post = request.POST['post']
    lati = request.POST['latitude']
    longi = request.POST['longitude']
    passwd = request.POST['passwd']
    cnfrmpass = request.POST['cnfrmpass']

    i=login.objects.filter(username=email)
    if i.exists():
        return JsonResponse({"status":"no"})
    else:

      if passwd == cnfrmpass:
        obj1 = login()
        obj1.username=email
        obj1.password=passwd
        obj1.usertype='user'
        obj1.save()


        obj = user()
        obj.name = name
        obj.email = email
        obj.phno = phno
        obj.pin = PIN
        obj.place = place
        obj.post = post
        obj.latitude = lati
        obj.longitude = longi
        obj.LOGIN = obj1
        obj.save()


        return JsonResponse({"status":"ok"})

def viewprofile(request):
    lid=request.POST['lid']
    data=user.objects.get(LOGIN=lid)

    return JsonResponse({"status":"ok","name":data.name,"email":data.email,"phno":data.phno,"PIN":data.pin,"place":data.place,"post":data.post})
def view_suggestion(request):
    rsid=request.POST['rsid']

    data=result.objects.get(id=rsid)
    return JsonResponse({"status":"ok","suggestion":data.suggestion,"sdate":data.sdate})

#
# import math
# def calculate_distance(lat1, lon1, lat2, lon2):
#     try:
#         lat1, lon1, lat2, lon2 = map(math.radians, [lat1, lon1, lat2, lon2])
#         dlat = lat2 - lat1
#         dlon = lon2 - lon1
#         a = math.sin(dlat / 2)  2 + math.cos(lat1) * math.cos(lat2) * math.sin(dlon / 2)  2
#         c = 2 * math.atan2(math.sqrt(a), math.sqrt(1 - a))
#         radius = 6371  # Radius of the Earth in kilometers
#         return radius * c
#     except:
#         pass
#
# def view_doctor(request):
#
#     try:
#         lt = float(request.POST['lt'])  # Given latitude
#         lg = float(request.POST['lg'])  # Given longitude
#         category_id = request.POST['id']  # Category ID
#         jb = doctor.objects.filter(CATEGORY=category_id)
#         jobs_with_distances = []
#         for i in jb:
#             try:
#                 worker_lat = float(i.latitude)
#                 worker_lon = float(i.longitude)
#             except ValueError:
#                 continue
#             distance = calculate_distance(lt, lg, worker_lat, worker_lon)
#             jobs_with_distances.append({
#                        "id": i.id,
#                 "name": i.name,
#                 "email": i.email,
#                 "phn": i.phno,
#                 "pin": i.pin,
#                 "post": i.post,
#                 "place": i.place,
#                 'distance': distance
#             })
#         jobs_with_distances.sort(key=lambda x: x['distance'])
#         return JsonResponse({"status": "ok", "data": jobs_with_distances})
#
#
#     except:
#         view = doctor.objects.filter(LOGIN__usertype="doctor")
#         a = []
#         for i in view:
#             a.append({
#                 "id": i.id,
#                 "name": i.name,
#                 "email": i.email,
#                 "phn": i.phno,
#                 "pin": i.pin,
#                 "post": i.post,
#                 "place": i.place,
#             })
#         return JsonResponse({"status": "ok", "data": a})
#


def view_doctor(request):
    lid=request.POST['lid']
    res=user.objects.get(LOGIN=lid)
    lati=res.latitude
    longi=res.longitude
    latitude = str(lati)
    longitude = str(longi)

    ###### NEAR-BY code

    gcd_formula = "6371 * acos(least(greatest(cos(radians(%s)) * cos(radians('" + latitude + "')) * cos(radians('" + longitude + "') - radians(%s)) + sin(radians(%s)) * sin(radians('" + latitude + "')), -1), 1))"
    print(gcd_formula)
    distance_raw_sql = RawSQL(
        gcd_formula, (latitude, longitude, latitude)
    )
    qry = doctor.objects.filter(LOGIN__usertype="doctor")
    a = []
    for i in qry:
        qs = doctor.objects.filter(id=i.id).annotate(
            distance=RawSQL(gcd_formula, (i.latitude, i.longtitude, i.latitude))).order_by('distance')
        a.append({
            "id": i.id,
            "name": i.name,
            "email": i.email,
            "phn": i.phno,
            "pin": i.pin,
            "post": i.post,
            "place": i.place,
        })
    #### Distance arranging.........................
    # def hospital_nearby_sort(e):
    #     return e['Hospital_distance']
    # a.sort(key=hospital_nearby_sort)
    return JsonResponse({"status": "ok", "data": a})




def view_schedule_book(request):
    did=request.POST['did']
    res=schedule.objects.filter(DOCTOR=did)
    ar=[]
    for i in res:
        ar.append({
            "start":i.starting_time,
            "end":i.ending_time,
            "date":i.date,
            "id":i.id,
            "status":i.status
        })
    return JsonResponse({"status":"ok","data":ar})




# def schedule_booking(request):
#     lid = request.POST['lid']
#     sid = request.POST['sid']
#     print(sid, "sid")
#     if booking.objects.filter(USER__LOGIN=lid).exists():
#         return JsonResponse({"status": None})
#     else:
#         b=booking.objects.filter(SCHEDULE__token= > booking.token):
#
#
#
#             m = booking.objects.filter(SCHEDULE=sid).aggregate(Max('token'))
#             if m['token__max'] is not None:
#                 tk = int(m['token__max']) + 1
#             else:
#                 tk = 1
#
#
#
#             res = booking.objects.filter(SCHEDULE=sid)
#             if res.exists():
#                 obj = booking()
#                 obj.USER = user.objects.get(LOGIN=lid)
#                 obj.SCHEDULE_id = sid
#                 obj.date = datetime.datetime.now().strftime("%Y-%m-%d")  # Using the current date
#                 obj.token = tk
#                 obj.save()
#             else:
#                 obj = booking()
#                 obj.USER = user.objects.get(LOGIN=lid)
#                 obj.SCHEDULE_id = sid
#                 obj.date = datetime.datetime.now()
#                 obj.token = 1
#                 obj.save()
#
#             return JsonResponse({"status": "ok"})

























from django.http import JsonResponse
from django.db.models import Max
from datetime import datetime
from .models import booking, user  # Assuming these are the correct models


def schedule_booking(request):
    lid = request.POST['lid']
    sid = request.POST['sid']
    import datetime

    # Check if the user already has a booking
    if booking.objects.filter(USER__LOGIN=lid,SCHEDULE=sid).exists():
        return JsonResponse({"status": "error", "message": "User already has a booking"})

    # Get the max token value for the given schedule (sid)
    max_token = booking.objects.filter(SCHEDULE_id=sid).aggregate(Max('token'))['token__max']

    # Calculate the new token value
    if max_token is not None:
        token = int(max_token) + 1
    else:
        token = 1

    # Create a new booking object and save it
    tt=schedule.objects.filter(id=sid)
    tk=tt[0].token
    res=booking.objects.filter(SCHEDULE=sid).count()
    print(tk,res,"yyyyyyyyyyyy")
    if int(res) >= int(tk):
        return JsonResponse({"status": "no"})
    else:
        obj = booking()
        obj.USER = user.objects.get(LOGIN=lid)  # Get the user by login ID
        obj.SCHEDULE_id = sid  # Assign the schedule ID
        obj.date = datetime.datetime.now().strftime("%Y-%m-%d")  # Using the current date
        obj.token = token  # Assign the token
        obj.save()  # Save the new booking
        return JsonResponse({"status": "ok", "message": "Booking created successfully", "token": token})


# def view_booking(request):
#     lid=request.POST['lid']
#     view = booking.objects.filter(USER__LOGIN=lid)
#     a = []
#     for i in view:
#         a.append({
#             "id": i.id,
#             "date": i.date,
#             "start": i.SCHEDULE.starting_time,
#             "end": i.SCHEDULE.ending_time,
#             "drname":i.SCHEDULE.DOCTOR.name,
#             "drphno":i.SCHEDULE.DOCTOR.phno,
#             "status":i.SCHEDULE.status
#
#         })
#     return JsonResponse({"status":"ok","data":a})


def view_booking(request):
    lid = request.POST['lid']


    view = booking.objects.filter(USER__LOGIN=lid).order_by('token')

    a = []
    for i in view:
        a.append({
            "id": i.id,
            "date": i.date,
            "start": i.SCHEDULE.starting_time,
            "end": i.SCHEDULE.ending_time,
            "drname": i.SCHEDULE.DOCTOR.name,
            "drphno": i.SCHEDULE.DOCTOR.phno,
            "status": i.SCHEDULE.status,
            "token":i.SCHEDULE.token
        })

    return JsonResponse({"status": "ok", "data": a})


import os
import keras
from keras.models import Sequential, load_model
from keras.layers import Conv2D, MaxPooling2D, AveragePooling2D, Dense, Dropout, Flatten
from keras.preprocessing.image import ImageDataGenerator
import numpy as np
import cv2
from sklearn.model_selection import train_test_split

def read_dataset1(path):
    data_list = []
    file_path = os.path.join(path)
    img = cv2.imread(file_path, cv2.IMREAD_GRAYSCALE)
    if img is None:
        print(f"Failed to read image: {file_path}")
        return np.asarray(data_list, dtype=np.float32)
    res = cv2.resize(img, (48, 48), interpolation=cv2.INTER_CUBIC)
    data_list.append(res)
    return np.asarray(data_list, dtype=np.float32)

def upload_img_result(request):


    uid=request.POST['uid']


    image=request.FILES['image']
    d = datetime.datetime.now().strftime("%Y%m%d-%H%M%S")
    fs = FileSystemStorage()
    fs.save(r"C:\Users\Sabi Shahi\PycharmProjects\SDD\SDDapp\static\image\\" + d + '.jpg', image)
    path = "/static/image/" + d + '.jpg'

    import tensorflow as tf
    import sys
    import os

    # Disable tensorflow compilation warnings
    os.environ['TF_CPP_MIN_LOG_LEVEL'] = '2'
    import tensorflow as tf

    # image_path = sys.argv[1]
    # image_path="C:\\Users\\ELCOT-Lenovo\\Documents\\images\\sign_dataset\\test\\A\\color_0_0016"
    # Read the image_data
    image_data = tf.gfile.FastGFile(
        r"C:\Users\Sabi Shahi\PycharmProjects\SDD\SDDapp\static\image\\" + d + '.jpg', 'rb').read()

    # Loads label file, strips off carriage return
    label_lines = [line.rstrip() for line
                   in tf.gfile.GFile(r"C:\Users\Sabi Shahi\PycharmProjects\SDD\SDDapp\logs\output_labels.txt")]

    # Unpersists graph from file
    with tf.gfile.FastGFile(r"C:\Users\Sabi Shahi\PycharmProjects\SDD\SDDapp\logs\output_graph.pb", 'rb') as f:
        graph_def = tf.GraphDef()
        graph_def.ParseFromString(f.read())
        _ = tf.import_graph_def(graph_def, name='')

    with tf.Session() as sess:
        # Feed the image_data as input to the graph and get first prediction
        softmax_tensor = sess.graph.get_tensor_by_name('final_result:0')

        predictions = sess.run(softmax_tensor, \
                               {'DecodeJpeg/contents:0': image_data})

        # Sort to show labels of first prediction in order of confidence
        top_k = predictions[0].argsort()[-len(predictions[0]):][::-1]

        print(top_k,"klklk")

        for node_id in top_k:
            human_string = label_lines[node_id]
            score = predictions[0][node_id]
            print('%s (score = %.5f)' % (human_string, score))
            obj=result()
            obj.result= human_string
            obj.date=datetime.datetime.now()
            obj.images=path
            obj.USER_id=uid
            obj.suggestion='pending'
            obj.sdate='pending'
            obj.save()
            return JsonResponse({"status": "ok"})
        return JsonResponse({"status": "Something went wrong"})

    #
    # if str(yhat_classes[0]) == "1":
    #     obj=result()
    #     obj.result= "Atopic Dermatitis"
    #     obj.date=datetime.datetime.now()
    #     obj.images=path
    #     obj.USER_id=uid
    #     obj.save()
    #
    # if str(yhat_classes[0]) == "2":
    #     obj=result()
    #     obj.result= "Benign keratosis"
    #     obj.date=datetime.datetime.now()
    #     obj.images=path
    #     obj.USER_id=uid
    #     obj.save()
    #
    # if str(yhat_classes[0]) == "3":
    #     obj=result()
    #     obj.result= "Dermatofibroma "
    #     obj.date=datetime.datetime.now()
    #     obj.images=path
    #     obj.USER_id=uid
    #     obj.save()
    #
    # if str(yhat_classes[0]) == "4":
    #     obj=result()
    #     obj.result= "Melanocytic nevus"
    #     obj.date=datetime.datetime.now()
    #     obj.images=path
    #     obj.USER_id=uid
    #     obj.save()
    #
    # if str(yhat_classes[0]) == "5":
    #     obj=result()
    #     obj.result= "Melanoma"
    #     obj.date=datetime.datetime.now()
    #     obj.images=path
    #     obj.USER_id=uid
    #     obj.save()
    #
    # if str(yhat_classes[0]) == "6":
    #     obj=result()
    #     obj.result= "Squamous cell carcinoma"
    #     obj.date=datetime.datetime.now()
    #     obj.images=path
    #     obj.USER_id=uid
    #     obj.save()
    #
    # if str(yhat_classes[0]) == "7":
    #     obj=result()
    #     obj.result= "Tinea Ringworm Candidiasis"
    #     obj.date=datetime.datetime.now()
    #     obj.images=path
    #     obj.USER_id=uid
    #     obj.save()
    #
    # if str(yhat_classes[0]) == "8":
    #     obj=result()
    #     obj.result= "Vascular lesion"
    #     obj.date=datetime.datetime.now()
    #     obj.images=path
    #     obj.USER_id=uid
    #     obj.save()

    # return JsonResponse({"status":"ok"})

def send_complaint(request):
    uid=request.POST['lid']
    cm=request.POST['com']



    obj=complaint()
    obj.cdate=datetime.datetime.now()
    obj.USER=user.objects.get(LOGIN=uid)
    obj.complaint=cm
    obj.reply="pending"
    obj.rdate="pending"
    obj.save()
    return JsonResponse({"status":"ok"})

def send_rating_rvw(request):
    rating=request.POST['rating']
    rev=request.POST['review']
    did=request.POST['did']
    print(did,"kkk")
    lid=request.POST['lid']
    obj=review()
    obj.rdate=datetime.datetime.now()
    obj.rating=rating
    obj.review=rev
    obj.USER = user.objects.get(LOGIN=lid)
    obj.DOCTOR_id=did
    obj.save()

    return JsonResponse({"status":"ok"})

def view_reply(request):
    uid=request.POST['uid']
    view = complaint.objects.filter(USER=uid)
    a = []
    for i in view:
        a.append({
            "id": i.id,
            "complaint": i.complaint,
            "cdate": i.cdate,
            "reply": i.reply,
            "rdate": i.rdate,
        })
    return JsonResponse({"status":"ok","data":a})

def view_dr_rating(request):
    did=request.POST['did']


    print(did,"did")
    rat=review.objects.filter(DOCTOR=did)
    a = []
    for i in rat:
        a.append({
            "r_id": i.id,
            "date": i.rdate,
            "name": i.USER_id,
            "review": i.review,
            "r1": i.rating,
        })


    return JsonResponse({"status": "ok", "data": a})


def view_result(request):
    uid = request.POST['uid']
    view = result.objects.filter(USER=uid)
    a = []
    for i in view:
        a.append({
            "id": i.id,
            "date": i.date,
            "image": i.images,
            "result": i.result,
        })
    return JsonResponse({"status": "ok", "data": a})


def change_paswd(request):
    oldpassword = request.POST['current']
    newpassword = request.POST['new']
    confirmpassword = request.POST['confirm']
    lid = request.POST['lid']
    res = login.objects.filter(id=lid, password=oldpassword)
    if res.exists():
        if newpassword == confirmpassword:
            login.objects.filter(id=lid).update(password=confirmpassword)
            return JsonResponse({"status":"ok"})
        return JsonResponse({"status":"mismatch"})
    return JsonResponse({"status":"no"})


# def notification(request):
#     lid=request.POST['lid']
#     count=len(booking.objects.filter(SCHEDULE__status="cancel",USER__LOGIN=lid,seen='notseen'))
#     print(count,"00000000")
#     if count >0 :
#         booking.objects.filter(SCHEDULE__status="cancel", USER__LOGIN=lid, seen='notseen').update(seen = 'seen')
#         return JsonResponse({"status": "ok","ln":count,"data":"Your booking is canceled"})
#     else:
#         return JsonResponse({"status":""})


def notification(request):
    try:
        lid = request.POST['lid']
        count = booking.objects.filter(SCHEDULE__status="cancel", USER__LOGIN=lid, seen='notseen').order_by('-id')
        ar = []
        for i in count:
            ar.append({
                "id": i.id,
                "name": i.SCHEDULE.DOCTOR.name,
                "date": i.SCHEDULE.date,
                "time": i.SCHEDULE.starting_time,
            })
        booking.objects.filter(SCHEDULE__status="cancel", USER__LOGIN=lid).update(seen='seen')
        return JsonResponse({"status": "ok", "data": ar, 'id': count[0].id})
    except:
        return JsonResponse({"status":""})
