"""SDD URL Configuration

The `urlpatterns` list routes URLs to views. For more information please see:
    https://docs.djangoproject.com/en/2.0/topics/http/urls/
Examples:
Function views
    1. Add an import:  from my_app import views
    2. Add a URL to urlpatterns:  path('', views.home, name='home')
Class-based views
    1. Add an import:  from other_app.views import Home
    2. Add a URL to urlpatterns:  path('', Home.as_view(), name='home')
Including another URLconf
    1. Import the include() function: from django.urls import include, path
    2. Add a URL to urlpatterns:  path('blog/', include('blog.urls'))
"""
from django.contrib import admin
from django.urls import path

from SDDapp import views

urlpatterns = [
    path('admin/', admin.site.urls),
    path('',views.log),
    path('log_post',views.log_post),
    path('viewdr', views.viewdr),
    path('view_approve_dr', views.view_approve_dr),
    path('view_user', views.view_user),
    path('view_review', views.view_review),
    path('view_complaint_reply', views.view_complaint_reply),
    path('send_reply/<id>', views.send_reply),
    path('sendrply_post/<id>', views.sendrply_post),
    path('change_pass', views.change_pass),
    path('changepw_post', views.changepw_post),
    path('adminhome', views.adminhome),
    path('approve_doc/<id>', views.approve_doc),
    path('reject_doc/<id>', views.reject_doc),
    #------------------------------------------------------
    path('register', views.register),
    path('register_post', views.register_post),
    path('viewpr', views.viewpr),
    path('addschd', views.addschd),
    path('addschd_post', views.addschd_post),
    path('view_schd', views.view_schd),
    path('edit_schedule/<id>', views.edit_schedule),
    path('edit_schd/<id>', views.edit_schd),
    path('delete_schd/<id>', views.delete_schd),
    path('viewbook', views.viewbook),
    path('view_pr_img_rslt/<id>', views.view_pr_img_rslt),
    path('view_pr_img_rslt', views.view_pr_img_rslt),
    path('view_rw_rtng', views.view_rw_rtng),
    path('change_pass_dr', views.change_pass_dr),
    path('changepw_post_dr', views.changepw_post_dr),
    path('drhome', views.drhome),
    path('view_pr_book', views.view_pr_book),
    path('send_suggestion/<id>', views.send_suggestion),
    path('send_sugg_post/<id>', views.send_sugg_post),

    # ------------------------------------------------------
    path('usr_login', views.usr_login),
    path('usr_register', views.usr_register),
    path('viewprofile', views.viewprofile),
    path('view_doctor', views.view_doctor),
    path('view_schedule_book',views.view_schedule_book),
    path('schedule_booking',views.schedule_booking),
    path('view_booking', views.view_booking),
    path('upload_img_result', views.upload_img_result),
    path('view_result', views.view_result),
    path('send_rating_rvw', views.send_rating_rvw),
    path('view_reply', views.view_reply),
    path('change_paswd', views.change_paswd),
    path('send_complaint', views.send_complaint),
    path('view_dr_rating', views.view_dr_rating),
    path('notification', views.notification),
    path('view_suggestion', views.view_suggestion),

]

